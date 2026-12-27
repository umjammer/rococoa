/*
 * Copyright 2007, 2008 Duncan McGregor
 *
 * This file is part of Rococoa, a library to allow Java to talk to Cocoa.
 *
 * Rococoa is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Rococoa is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Rococoa.  If not, see <http://www.gnu.org/licenses/>.
 */

package org.rococoa.internal;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.lang.ref.Reference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import com.sun.jna.Function;
import com.sun.jna.Library;
import com.sun.jna.NativeLibrary;
import com.sun.jna.NativeLong;
import com.sun.jna.Structure;
import org.rococoa.ID;
import org.rococoa.RococoaException;
import org.rococoa.Selector;

import static java.lang.System.getLogger;


/**
 * Very special case InvocationHandler that invokes the correct message dispatch
 * function for different return types.
 * <p>
 * Either objc_msgSend or objc_msgSend_stret should be called, depending on the
 * return type. The latter is usually for struct by value, but the former is
 * used for small structs on Intel! Oh and the call has to be mangled in all
 * cases as the result is returned on the stack, but is different sizes
 * depending on its type. Luckily jna and libffi take care of the details -
 * provided they know what the return type is.
 * <p>
 * This InvocationHandler is passed the return type as the first arg to the method call that it
 * intercepts, it uses it to determine which function to call, and removes it before
 * calling invoking.
 *
 * @author duncan
 * @see "http://www.cocoabuilder.com/archive/message/cocoa/2006/6/25/166236"
 * @see "http://developer.apple.com/mac/library/documentation/DeveloperTools/Conceptual/LowLevelABI/Mac_OS_X_ABI_Function_Calls.pdf"
 * @see "http://www.sealiesoftware.com/blog/archive/2008/10/30/objc_explain_objc_msgSend_stret.html"
 * <p>
 * Note also that there is an objc_msgSend_fret that is used supposed to be for
 * floating point return types, but that I haven't (yet) had to use.
 * @see "http://www.sealiesoftware.com/blog/archive/2008/11/16/objc_explain_objc_msgSend_fpret.html"
 */
class MsgSendHandler implements InvocationHandler {

    private static final Logger logger = getLogger("org.rococoa.foundation");

    /**
     * @see "com.sun.jna.Function#OPTION_INVOKING_METHOD"
     */
    private static final String OPTION_INVOKING_METHOD = "invoking-method";

    private final static int I386_STRET_CUTOFF = 9;
    private final static int IA64_STRET_CUTOFF = 17;

    private final static int STRET_CUTOFF = NativeLong.SIZE == 8 ? IA64_STRET_CUTOFF : I386_STRET_CUTOFF;

    public final static boolean AARCH64 = System.getProperty("os.arch").trim().equalsIgnoreCase("aarch64");
    public final static boolean PPC = System.getProperty("os.arch").trim().equalsIgnoreCase("ppc");

    /**
     * Signatures for variadic calls, index is the count of named arguments - 1 (except receiver and selector).
     */
    private final static Method[] OBJC_MSGSEND_VARIADIC = new Method[8];

    static {
        try {
            for (int named = 1; named <= OBJC_MSGSEND_VARIADIC.length; named++) {
                Class<?>[] types = new Class<?>[2 + named + 1];
                Arrays.fill(types, Object.class);
                types[0] = ID.class;
                types[1] = Selector.class;
                types[types.length - 1] = Object[].class;
                OBJC_MSGSEND_VARIADIC[named - 1] = MsgSendLibrary.class.getDeclaredMethod("objc_msgSend", types);
            }
        } catch (NoSuchMethodException x) {
            throw new RococoaException(x);
        }
    }

    private final Function objc_msgSend;
    /** doesn't exist on aarch64 */
    private final Function objc_msgSend_stret;

    private final RococoaTypeMapper rococoaTypeMapper = new RococoaTypeMapper();

    public MsgSendHandler(NativeLibrary lib) {
        this.objc_msgSend = lib.getFunction("objc_msgSend");
        this.objc_msgSend_stret = AARCH64 ? null : lib.getFunction("objc_msgSend_stret");
    }

    /**
     * @param args 0: return type,
     *             1: id,
     *             2: selector,
     *             3: is the Objective-C method variadic,
     *             4: method args
     * @see MsgSendLibrary#syntheticSendMessage
     */
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) {
        Class<?> returnType = (Class<?>) args[0];
        Selector selector = (Selector) args[2];
        boolean variadic = (Boolean) args[3];
        Object[] methodArgs = args[4] != null ? (Object[]) args[4] : new Object[0];
logger.log(Level.TRACE, "invoke: " + returnType.getSimpleName() + " " + selector.getName() + "(" + Arrays.toString(methodArgs) + "), " + methodArgs.length + ", variadic: " + variadic);

        Map<String, Object> options = new HashMap<>();
        options.put(Library.OPTION_TYPE_MAPPER, rococoaTypeMapper);
        if (variadic) {
            int named = namedArgumentCount(selector);
            methodArgs = variadicArgs(methodArgs, named);
            options.put(OPTION_INVOKING_METHOD, OBJC_MSGSEND_VARIADIC[named - 1]);
        }
        // without the invoking method JNA makes a plain, non-variadic call with any number of arguments

        Object[] nativeArgs = new Object[2 + methodArgs.length];
        nativeArgs[0] = args[1];
        nativeArgs[1] = selector;
        System.arraycopy(methodArgs, 0, nativeArgs, 2, methodArgs.length);
        try {
            return functionFor(returnType).invoke(returnType, nativeArgs, options);
        } finally {
            // the native side gets ids only, the wrappers must not be released during the call
            Reference.reachabilityFence(args);
            for (Object arg : methodArgs) {
                Reference.reachabilityFence(arg);
            }
        }
    }

    /** A selector has one colon per named argument, variadic arguments don't appear in it. */
    static int namedArgumentCount(Selector selector) {
        int named = (int) selector.getName().chars().filter(c -> c == ':').count();
        if (named < 1 || named > OBJC_MSGSEND_VARIADIC.length) {
            throw new IllegalArgumentException("unsupported variadic selector: " + selector.getName());
        }
        return named;
    }

    /**
     * Promotes variadic floats to double as C does, and appends the null that
     * nil-terminated methods need (others ignore it).
     */
    static Object[] variadicArgs(Object[] args, int named) {
        Object[] result = Arrays.copyOf(args, args.length + 1);
        for (int i = named; i < args.length; i++) {
            if (result[i] instanceof Float f) {
                result[i] = f.doubleValue();
            }
        }
        return result;
    }

    private Function functionFor(Class<?> returnType) {
        if (AARCH64 || !Structure.ByValue.class.isAssignableFrom(returnType) || !Structure.class.isAssignableFrom(returnType)) {
            return objc_msgSend;
        }
        if (PPC) {
            // on ppc32 structs never return in registers
            return objc_msgSend_stret;
        }
        try {
            // on i386 structs with sizeof exactly equal to 1, 2, 4, or 8 return in registers
            Structure prototype = (Structure) returnType.getDeclaredConstructor().newInstance();
            return prototype.size() < STRET_CUTOFF ? objc_msgSend : objc_msgSend_stret;
        } catch (InstantiationException | IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
            throw new RococoaException(e);
        }
    }
}
