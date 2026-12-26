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

package org.rococoa;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import com.sun.jna.Pointer;
import net.bytebuddy.ByteBuddy;
import net.bytebuddy.description.method.MethodDescription;
import net.bytebuddy.description.modifier.Visibility;
import net.bytebuddy.dynamic.DynamicType;
import net.bytebuddy.dynamic.scaffold.subclass.ConstructorStrategy;
import net.bytebuddy.implementation.Implementation;
import net.bytebuddy.implementation.MethodDelegation;
import net.bytebuddy.implementation.bytecode.member.MethodInvocation;
import net.bytebuddy.implementation.bytecode.member.MethodReturn;
import net.bytebuddy.implementation.bytecode.member.MethodVariableAccess;
import net.bytebuddy.matcher.ElementMatchers;
import org.rococoa.cocoa.CFIndex;
import org.rococoa.cocoa.foundation.NSArray;
import org.rococoa.cocoa.foundation.NSDictionary;
import org.rococoa.internal.OCInvocationCallbacks;
import org.rococoa.internal.ObjCObjectInvocationHandler;
import org.rococoa.internal.VarArgsUnpacker;

import static java.lang.System.getLogger;


/**
 * Static factory for creating Java wrappers for Objective-C instances, and Objective-C
 * wrappers for Java instances. <strong>START HERE</strong>.
 *
 * @author duncan
 */
public abstract class Rococoa  {

    private static final Logger logger = getLogger("org.rococoa.proxy");

    /**
     * Create a Java NSClass representing the Objective-C class with ocClassName
     */
    public static <T extends ObjCClass> T createClass(String ocClassName, Class<T> type) {
        return wrap(Foundation.getClass(ocClassName), type, false);
    }

    /**
     * Create a Java NSObject representing an instance of the Objective-C class
     * ocClassName. The Objective-C instance is created by calling the static 
     * factory method named ocMethodName, passing args.
     */
    public static <T extends ObjCObject> T create(String ocClassName, Class<T> javaClass, String ocMethodName, Object... args) {
        return create(ocClassName, javaClass, null, ocMethodName, args);
    }

    public static <T extends ObjCObject> T create(String ocClassName, Class<T> javaClass, Method method, String ocMethodName, Object... args) {
        boolean weOwnObject = Foundation.selectorNameMeansWeOwnReturnedObject(ocMethodName);

        // If we don't own the object we know that it has been autorelease'd
        // But we need to own these objects, so that they are not dealloc'd when
        // the pool is release'd. So we retain them.
        // Objects that we own (because they were created with 'alloc' or 'new')
        // have not been autorelease'd, so we don't retain them.
        boolean retain = !weOwnObject;
        return create(ocClassName, javaClass, method, ocMethodName, retain, args);
    }

    /**
     * Create a Java NSObject representing an instance of the Objective-C class
     * ocClassName, created with the class method <code>+new</code>.
     */
    public static <T extends ObjCObject> T create(String ocClassName, Class<T> javaClass) {
        return create(ocClassName, javaClass, "new");
    }

    private static <T extends ObjCObject> T create(String ocClassName, Class<T> javaClass, Method method,
            String ocFactoryName, 
            boolean retain,
            Object... args) {
logger.log(Level.TRACE, String.format("creating [%s (%s)].%s(%s)", ocClassName, javaClass.getName(), ocFactoryName, new VarArgsUnpacker(args)));
        ID ocClass = Foundation.getClass(ocClassName);
        ID ocInstance = Foundation.send(ocClass, ocFactoryName, ID.class, method, args);
        CFIndex initialRetainCount = Foundation.cfGetRetainCount(ocInstance);
        T result = wrap(ocInstance, javaClass, retain);
        checkRetainCount(ocInstance, retain ? initialRetainCount.intValue() + 1 : initialRetainCount.intValue());
        return result;
    }

    /**
     * Create a Java NSObject wrapping an existing Objective-C instance, represented
     * by id.
     *
     * The NSObject is retained, and released when the object is GC'd.
     */
    public static <T extends ObjCObject> T wrap(ID id, Class<T> javaClass) {
        return wrap(id, javaClass, true);
    }

    /**
     * Create a Java NSObject down-casting an existing NSObject to a more derived
     * type.
     */
    public static <T extends ObjCObject> T cast(ObjCObject object, Class<T> desiredType) {
        if (object == null) {
            return null;
        }
        return wrap(object.id(), desiredType, true);
    }

    public static <T extends ObjCObject> T wrap(ID id, Class<T> javaClass, boolean retain) {
        if (id == null || id.isNull()) {
            return null;
        }
        // Why would we not want to retain? Well if we are wrapping a Core Foundation
        // created object, or one created with new (alloc init), it will not
        // have been autorelease'd. 
        ObjCObjectInvocationHandler invocationHandler = new ObjCObjectInvocationHandler(id, javaClass, retain);
        T wrapper = createProxy(javaClass, invocationHandler);
        invocationHandler.releaseWith(wrapper);
        return wrapper;
    }

    /**
     * Return the ID of a new Objective-C object that will forward messages to
     * javaObject.
     *
     * Keep hold of the ID all the time that methods may be invoked on the Obj-C
     * object, otherwise the callbacks may be GC'd, with amusing consequences.
     *
     * @deprecated because the OC proxy object is never released. 
     *  Use {@link Rococoa#proxy} instead.
     */
    @Deprecated
    public static ID wrap(Object javaObject) {
        OCInvocationCallbacks callbacks = new OCInvocationCallbacks(javaObject);
        ID idOfOCProxy = Foundation.newOCProxy(callbacks);
        // idOfOCProxy is owned by us, and we have to release it at some stage
        return new ProxyID(idOfOCProxy, callbacks);
    }

    /**
     * Return a new Objective-C object that will forward messages to javaObject, 
     * for use in delegates, notifications etc.
     *
     * You need to keep a reference to the returned value for as long as it is
     * active. When it is GC'd, it will release the Objective-C proxy.
     */
    public static ObjCObject proxy(Object javaObject) {
        return proxy(javaObject, ObjCObject.class);
    }

    public static <T extends ObjCObject> T proxy(Object javaObject, Class<T> javaType) {
        ID proxyID = wrap(javaObject);
        // we own the proxyID, so by wrapping it as NSObject, we can arrange for
        // it to be release'd when the NSObject is finalized
        return wrap(proxyID, javaType, false);
    }

    /**
     * Create a java.lang.reflect.Proxy or ByteBuddy proxy of type, which forwards
     * invocations to invocationHandler.
     */
    @SuppressWarnings("unchecked")
    private static <T> T createProxy(Class<T> type, ObjCObjectInvocationHandler invocationHandler) {
        if (type.isInterface()) {
logger.log(Level.TRACE, "createProxy: java: " + type);
            return (T) Proxy.newProxyInstance(
                invocationHandler.getClass().getClassLoader(), 
                new Class[] {type}, invocationHandler);
        } else {
logger.log(Level.TRACE, "createProxy: ByteBuddy: " + type);
            try {
                // TODO cache, TypeCache breaks instance individuality
                DynamicType.Unloaded<T> unloaded = new ByteBuddy()
                        .subclass(type, ConstructorStrategy.Default.NO_CONSTRUCTORS)
                        .name(type.getName() + "$$ByRococoa")
                        // write the constructor by hand: byte buddy does not imitate a constructor
                        // it thinks invisible (e.g. a private one of a private class), but the proxy
                        // is a nestmate of type (see #defineProxyClass), so it can call that.
                        .defineConstructor(Visibility.PUBLIC)
                        .intercept(new Implementation.Simple(
                                MethodVariableAccess.loadThis(),
                                MethodInvocation.invoke(new MethodDescription.ForLoadedConstructor(type.getDeclaredConstructor())),
                                MethodReturn.VOID))
                        // name the target: the handler also has the java.lang.reflect
                        // InvocationHandler#invoke, and without this both are candidates and
                        // the winner is decided by which one happens to have more parameters
                        // only abstract methods and the special ones (see ObjCObjectInvocationHandler#intercept),
                        // a concrete Java method is left as it is, so it runs without a super call.
                        // that keeps the proxy free of auxiliary types (@SuperCall), which could not
                        // refer to the proxy defined as a hidden class.
                        .method(ElementMatchers.isAbstract()
                                .or(ElementMatchers.isToString().and(ElementMatchers.isDeclaredBy(Object.class)))
                                .or(ElementMatchers.isEquals().and(ElementMatchers.isDeclaredBy(Object.class))))
                        .intercept(MethodDelegation.withDefaultConfiguration()
                                .filter(ElementMatchers.named("intercept"))
                                .to(invocationHandler))
                        .make();
                return defineProxyClass(type, unloaded).getDeclaredConstructor().newInstance();
            } catch (InstantiationException | IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
                logger.log(Level.ERROR, e.getMessage(), e);
                throw new IllegalStateException(e);
            }
        }
    }

    /**
     * Defines the generated subclass of {@code type}.
     * <p>
     * The subclass is defined as a hidden class that is a nestmate of {@code type},
     * in {@code type}'s own class loader and package. So {@code type} and its
     * constructor may be private or package-private (e.g. {@code private static abstract class _class_}).
     * <p>
     * A plain {@code load(type.getClassLoader())} would put the subclass in a child
     * class loader, i.e. another runtime package, where only a public {@code type}
     * is accessible. That is used only when a private lookup on {@code type} is
     * not granted (e.g. {@code type} is in a named module that does not open its package to rococoa).
     */
    @SuppressWarnings("unchecked")
    private static <T> Class<? extends T> defineProxyClass(Class<T> type, DynamicType.Unloaded<T> unloaded) {
        MethodHandles.Lookup lookup;
        try {
            lookup = MethodHandles.privateLookupIn(type, MethodHandles.lookup());
        } catch (IllegalAccessException e) {
logger.log(Level.DEBUG, "createProxy: no private lookup on " + type + ", fall back to a child class loader: " + e.getMessage());
            return unloaded.load(type.getClassLoader()).getLoaded();
        }
        try {
            Class<?> c = lookup.defineHiddenClass(unloaded.getBytes(), false, MethodHandles.Lookup.ClassOption.NESTMATE).lookupClass();
            // set the delegation target field etc. before the class is initialized
            unloaded.getLoadedTypeInitializers().get(unloaded.getTypeDescription()).onLoad(c);
            return (Class<? extends T>) c;
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    // Public only because JNA doesn't call setAccessible to access ctor.
    public static class ProxyID extends ID {
        // used to prevent callbacks being GC'd as long as we hang onto this ID
        @SuppressWarnings("unused")
        private OCInvocationCallbacks callbacks;

        public ProxyID() {
            // required by jna
        }

        public ProxyID(ID anotherID, OCInvocationCallbacks callbacks) {
            super(anotherID);
            this.callbacks = callbacks;
        }
    }

    private static void checkRetainCount(ID ocInstance, int expected) {
        CFIndex retainCount = Foundation.cfGetRetainCount(ocInstance);
        if (retainCount.intValue() != expected) {
            logger.log(Level.WARNING, "Created an object which had a retain count of " + retainCount + " not " + expected);
        }
    }

    /**
     * Toll-Free Bridging __bridge
     * @see "https://developer.apple.com/library/archive/documentation/General/Conceptual/CocoaEncyclopedia/Toll-FreeBridgin/Toll-FreeBridgin.html#//apple_ref/doc/uid/TP40010810-CH2"
     */
    public static NSArray toNSArray(Pointer p) {
        ID id = Foundation.getRococoaLibrary().bridgeArray(p);
        return wrap(id, NSArray.class);
    }

    /** Toll-Free Bridging __bridge */
    public static NSDictionary toNSDictionary(Pointer p) {
        ID id = Foundation.getRococoaLibrary().bridgeDictionary(p);
        return wrap(id, NSDictionary.class);
    }

    /**
     * Enforce static factory-ness.
     */
    private Rococoa() {
    }
}
