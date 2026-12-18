package org.rococoa;

import com.sun.jna.NativeLibrary;
import org.junit.jupiter.api.Test;
import org.rococoa.cocoa.CFRange;
import org.rococoa.cocoa.foundation.NSArray;
import org.rococoa.cocoa.foundation.NSNumber;
import org.rococoa.cocoa.foundation.NSObject;
import org.rococoa.cocoa.foundation.NSString;
import org.rococoa.test.RococoaTestCase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;


/**
 * Non-variadic Objective-C methods must be called as non-variadic with any number of arguments,
 * variadic ones must be called as variadic.
 */
class MsgSendCallingConventionTest extends RococoaTestCase {

    private interface StringClass extends ObjCClass {
        NSString stringWithFormat(String format, Object... args);
        NSString alloc();
    }

    private interface FormattableString extends ObjCObject {
        NSString initWithFormat_locale(String format, NSObject locale, Object... args);
    }

    private interface ArrayClass extends ObjCClass {
        NSArray arrayWithObjects(NSObject... objects);
    }

    private static final StringClass STRING = Rococoa.createClass("NSString", StringClass.class);
    private static final ArrayClass ARRAY = Rococoa.createClass("NSArray", ArrayClass.class);

    @Test
    void moreThanEightArguments() {
        NativeLibrary.getInstance("AppKit");
        ID rep = Foundation.sendReturnsID(Foundation.getClass("NSBitmapImageRep"), "alloc");
        ID colorSpace = Foundation.cfString("NSDeviceRGBColorSpace");
        rep = Foundation.sendReturnsID(rep,
                "initWithBitmapDataPlanes:pixelsWide:pixelsHigh:bitsPerSample:samplesPerPixel:"
                        + "hasAlpha:isPlanar:colorSpaceName:bytesPerRow:bitsPerPixel:",
                null, 17L, 19L, 8L, 4L, true, false, colorSpace, 128L, 32L);
        assertFalse(rep.isNull());
        assertEquals(17L, Foundation.send(rep, "pixelsWide", long.class));
        assertEquals(19L, Foundation.send(rep, "pixelsHigh", long.class));
        assertTrue(Foundation.send(rep, "hasAlpha", boolean.class));
        assertFalse(Foundation.send(rep, "isPlanar", boolean.class));
        assertEquals(128L, Foundation.send(rep, "bytesPerRow", long.class));
        assertEquals(32L, Foundation.send(rep, "bitsPerPixel", long.class));
        Foundation.cfRelease(rep);
        Foundation.cfRelease(colorSpace);
    }

    @Test
    void structByValueArgument() {
        ID value = Foundation.sendReturnsID(Foundation.getClass("NSValue"), "valueWithRange:", CFRange.make(3, 5));
        CFRange range = Foundation.send(value, "rangeValue", CFRange.class);
        assertEquals(3, range.getLocation());
        assertEquals(5, range.getLength());
    }

    @Test
    void variadicFormat() {
        assertEquals("none", STRING.stringWithFormat("none").toString());
        assertEquals("7 2.50 1.25 x 1", STRING.stringWithFormat("%d %.2f %.2f %@ %d",
                7, 2.5f, 1.25d, NSString.stringWithString("x"), true).toString());
        assertEquals("1 2 3 4 5 6 7 8 9 10 11", STRING.stringWithFormat("%d %d %d %d %d %d %d %d %d %d %d",
                1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11).toString());
    }

    @Test
    void variadicWithSeveralNamedArguments() {
        FormattableString string = Rococoa.wrap(STRING.alloc().id(), FormattableString.class);
        assertEquals("4 0.5", string.initWithFormat_locale("%d %.1f", null, 4, 0.5f).toString());
    }

    @Test
    void variadicNilTerminated() {
        assertEquals(0, ARRAY.arrayWithObjects().count());
        NSObject[] numbers = new NSObject[12];
        for (int i = 0; i < numbers.length; i++) {
            numbers[i] = NSNumber.numberWithInt(i);
        }
        NSArray array = ARRAY.arrayWithObjects(numbers);
        assertEquals(12, array.count());
        assertEquals(11, Rococoa.cast(array.objectAtIndex(11), NSNumber.class).intValue());
    }
}
