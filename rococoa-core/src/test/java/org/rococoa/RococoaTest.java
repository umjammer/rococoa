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

import org.junit.jupiter.api.Test;
import org.rococoa.cocoa.foundation.NSArray;
import org.rococoa.cocoa.foundation.NSDate;
import org.rococoa.cocoa.foundation.NSNumber;
import org.rococoa.cocoa.foundation.NSObject;
import org.rococoa.cocoa.foundation.NSProcessInfo;
import org.rococoa.cocoa.foundation.NSString;
import org.rococoa.test.RococoaTestCase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@SuppressWarnings("nls")
public class RococoaTest extends RococoaTestCase {
        
    @Test public void testCreate() {
        NSNumber fortyTwo = NSNumber.numberWithInt(42);
        assertEquals(42, fortyTwo.intValue());        
    }
    
    @Test public void testEqualsWithAliases() {
        NSNumber fortyTwo = NSNumber.numberWithInt(42);
        NSNumber fortyTwoAlias = Rococoa.wrap(fortyTwo.id(), NSNumber.class);
        NSNumber fortyThree = NSNumber.numberWithInt(43);
        assertEquals(fortyTwo, fortyTwoAlias);
        assertEquals(fortyTwoAlias, fortyTwo);
        assertNotEquals(fortyTwo, fortyThree);
        assertNotEquals(null, fortyTwo);
    }
        
    @Test public void testEqualsMapsToIsEqual() {
        NSString s1 = NSString.stringWithString("string");
        NSString s2 = NSString.stringWithString("STRING").lowercaseString();
        assertNotSame(s1, s2);
        assertNotEquals(s1.id(), s2.id());
        assertEquals(s1, s2);
    }
   
    @Test public void testReturnTypes() {
        NSNumber e = NSNumber.numberWithDouble(Math.E);
        assertEquals(2, e.intValue());
        assertEquals(2, e.longValue());
        assertEquals((float) Math.E, e.floatValue(), 0.001);
        assertEquals(Math.E, e.doubleValue(), 0.001);
    }
    
    @Test public void testPassOCObject() {
        NSNumber fortyTwo = NSNumber.numberWithInt(42);
        NSNumber e = NSNumber.numberWithDouble(Math.E);
        
        assertEquals(-1, e.compare(fortyTwo));
        assertEquals(0, e.compare(e));
        assertEquals(1, fortyTwo.compare(e));
    }
    
    @Test public void testStringMarshalling() {
        NSString string = NSString.stringWithString("Hello world");
        assertTrue(string.isEqualToString("Hello world"));
        assertFalse(string.isEqualToString("Hello worldy"));
    }
    
    @Test public void testKeywordMethod() {
        // TODO - this method doesn't actually test keyword methods any more
        NSDate epoc = NSDate.dateWithTimeIntervalSince1970(0);
        assertEquals(0, epoc.timeIntervalSince1970(), 0.000001);
        NSDate anotherDate = NSDate.dateWithTimeIntervalSince1970(40d);
        assertEquals(40, anotherDate.timeIntervalSince1970(), 0.000001);
    }

    @Test public void testVarags() {
        NSArray array = NSArray.arrayWithObjects(
                NSNumber.numberWithBool(true),
                NSNumber.numberWithInt(42),
                NSDate.dateWithTimeIntervalSince1970(666),
                null); // required by NSArray
        assertNotNull(array);
        assertFalse(array.id().isNull());
        assertEquals(3, array.count());
    }
    
    public interface OddClass extends ObjCClass {
        NSObject numberWithInt(int value);
    }

    @Test public void testDownCast() {
        // this is OK
        NSNumber numberAsObject = NSNumber.numberWithInt(42);
        assertEquals(42, numberAsObject.intValue());
        
        // but when defined return type is NSObject, we can't cast Java objects
        OddClass nsClass = Rococoa.createClass("NSNumber", OddClass.class);
        NSObject returnAsObject = nsClass.numberWithInt(42);
        try {
            ((NSNumber) returnAsObject).intValue();
            fail();
        } catch (ClassCastException expected) {}
        
        // we need to do this
        assertEquals(42, Rococoa.cast(returnAsObject, NSNumber.class).intValue());
    }
    
    @Test public void testToString() {
        NSNumber fortyTwo = NSNumber.numberWithInt(42);
        assertEquals("42", fortyTwo.toString());        
    }
    
    @Test public void testGeneratedClassName() {
        NSString string = NSString.stringWithString("Hello World");
        Class<? extends NSString> stringClass = string.getClass();
        assertEquals(NSString.class.getPackage().getName(), stringClass.getPackage().getName()); // TODO bb
        // a hidden class, its name has a suffix like "/0x0000..."
        assertTrue(stringClass.getSimpleName().startsWith("NSString$$ByRococoa"), stringClass.getSimpleName());
        assertTrue(stringClass.isHidden());
    }

    /** a private class proxy type, its implicit constructor is private also */
    private static abstract class PrivateNSProcessInfoClass implements ObjCClass {
        public abstract NSProcessInfo processInfo();
    }

    /** a package-private class proxy type */
    static abstract class PackagePrivateNSProcessInfoClass implements ObjCClass {
        public abstract NSProcessInfo processInfo();
    }

    @Test public void testPrivateClassProxy() {
        PrivateNSProcessInfoClass c = Rococoa.createClass("NSProcessInfo", PrivateNSProcessInfoClass.class);
        assertEquals(ProcessHandle.current().pid(), c.processInfo().processIdentifier());
        // org.rococoa.cocoa.foundation.NSProcessInfo._class_ is private
        assertEquals(ProcessHandle.current().pid(), NSProcessInfo.processInfo().processIdentifier());
    }

    @Test public void testPackagePrivateClassProxy() {
        PackagePrivateNSProcessInfoClass c = Rococoa.createClass("NSProcessInfo", PackagePrivateNSProcessInfoClass.class);
        assertEquals(ProcessHandle.current().pid(), c.processInfo().processIdentifier());
    }
}
