package org.rococoa;

import java.lang.ref.WeakReference;
import java.util.function.BooleanSupplier;

import org.junit.jupiter.api.Test;
import org.rococoa.cocoa.foundation.NSObject;
import org.rococoa.test.RococoaTestCase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;


/**
 * The Objective-C object is released when its wrapper is garbage collected, not when the JVM exits.
 */
public class WrapperReleaseTest extends RococoaTestCase {

    public abstract static class NSMutableString extends NSObject {
        private static final _Class CLASS = Rococoa.createClass("NSMutableString", _Class.class);
        private interface _Class extends ObjCClass {
            NSMutableString alloc();
        }
        public abstract NSMutableString initWithString(String s);
        public abstract long length();
    }

    private static ID newObject() {
        return Foundation.sendReturnsID(Foundation.getClass("NSObject"), "new");
    }

    private static int retainCount(ID id) {
        return Foundation.cfGetRetainCount(id).intValue();
    }

    private static boolean eventually(BooleanSupplier condition) throws InterruptedException {
        for (int i = 0; i < 100; i++) {
            if (condition.getAsBoolean()) return true;
            gc();
            Thread.sleep(20);
        }
        return false;
    }

    private static void wrapManyTimes(ID id) {
        for (int i = 0; i < 50; i++) {
            NSObject o = Rococoa.wrap(id, NSObject.class);
            Rococoa.cast(o, NSObject.class).description();
        }
    }

    @Test
    void collectedWrapperReleases() throws Exception {
        ID id = newObject();
        wrapManyTimes(id);
        assertTrue(eventually(() -> retainCount(id) == 1), "retain count: " + retainCount(id));
        gc();
        Thread.sleep(100);
        assertEquals(1, retainCount(id), "released once only");
        Foundation.cfRelease(id);
    }

    @Test
    void reachableWrapperKeeps() throws Exception {
        ID id = newObject();
        NSObject o = Rococoa.wrap(id, NSObject.class);
        gc();
        Thread.sleep(200);
        assertEquals(2, retainCount(id));
        assertNotNull(o.description());
        Foundation.cfRelease(id);
    }

    /** a delegate which knows its own proxy is a cycle, it must be collected nevertheless */
    public static class Delegate {
        ObjCObject self;
    }

    private static WeakReference<Delegate> delegate() {
        Delegate d = new Delegate();
        d.self = Rococoa.proxy(d);
        return new WeakReference<>(d);
    }

    @Test
    void delegateKnowingItsProxyIsCollected() throws Exception {
        WeakReference<Delegate> d = delegate();
        assertTrue(eventually(() -> d.get() == null));
    }

    /** alloc of a class cluster gives a placeholder, init another object */
    @Test
    void initReturningAnotherObject() throws Exception {
        NSMutableString s = NSMutableString.CLASS.alloc().initWithString("a mutable string, not a tagged one");
        ID id = s.id();
        assertEquals(2 - 1, retainCount(id), "owned once, by the wrapper");
        gc();
        Thread.sleep(200);
        assertEquals(34, s.length());
        for (int i = 0; i < 200; i++) NSMutableString.CLASS.alloc().initWithString("string number " + i + " which is thrown away");
        gc();
        Thread.sleep(200);
        assertEquals(1, retainCount(s.id()));
    }

    @Test
    void isInstance() {
        ID id = newObject();
        assertTrue(Foundation.isInstance(id, "NSObject"));
        assertFalse(Foundation.isInstance(id, "NSArray"));
        assertFalse(Foundation.isInstance(id, "NoSuchClass"));
        Foundation.cfRelease(id);
    }

    @Test
    void owningSelectors() {
        for (String s : new String[] {"alloc", "allocWithZone:", "new", "newObject", "copy", "copyWithZone:", "mutableCopy", "copyCommit:"})
            assertTrue(Foundation.selectorNameMeansWeOwnReturnedObject(s), s);
        for (String s : new String[] {"newlineCharacterSet", "isCopy", "initWithSet:copyItems:", "copyright", "allocator", "description"})
            assertFalse(Foundation.selectorNameMeansWeOwnReturnedObject(s), s);
    }
}
