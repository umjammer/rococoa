/*
 * Copyright 2007, 2008, 2009 Duncan McGregor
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

import com.sun.jna.Library;
import org.rococoa.ID;
import org.rococoa.Selector;


/**
 * JNA Library for special message send calls, called and marshalled specially.
 * <p>
 * objc_msgSend must be called with the calling convention of the Objective-C method that is
 * finally reached. Variadic and non-variadic conventions differ: on Apple arm64 variadic
 * arguments are always on the stack, and everywhere variadic floats are promoted to double.
 * So only methods that are variadic in Objective-C may be called as variadic.
 *
 * @see "https://github.com/java-native-access/jna/issues/1476#issuecomment-1292804072"
 */
public interface MsgSendLibrary extends Library {

    /**
     * This doesn't exist in the library, but is synthesised by {@link MsgSendHandler}.
     *
     * @param variadic true only if the Objective-C method itself is variadic
     * @param args     deliberately not declared as {@code Object...}, because JNA would promote floats
     *                 and append a null
     */
    Object syntheticSendMessage(Class<?> returnType, ID receiver, Selector selector, boolean variadic, Object[] args);

    // We don't call these directly. They only tell JNA how many arguments are named (= not variadic)
    // when calling a variadic Objective-C method.
    Object objc_msgSend(ID receiver, Selector selector, Object arg1, Object... varargs);
    Object objc_msgSend(ID receiver, Selector selector, Object arg1, Object arg2, Object... varargs);
    Object objc_msgSend(ID receiver, Selector selector, Object arg1, Object arg2, Object arg3, Object... varargs);
    Object objc_msgSend(ID receiver, Selector selector, Object arg1, Object arg2, Object arg3, Object arg4, Object... varargs);
    Object objc_msgSend(ID receiver, Selector selector, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5, Object... varargs);
    Object objc_msgSend(ID receiver, Selector selector, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5, Object arg6, Object... varargs);
    Object objc_msgSend(ID receiver, Selector selector, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5, Object arg6, Object arg7, Object... varargs);
    Object objc_msgSend(ID receiver, Selector selector, Object arg1, Object arg2, Object arg3, Object arg4, Object arg5, Object arg6, Object arg7, Object arg8, Object... varargs);
}
