/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package org.rococoa.cocoa.foundation;

import org.rococoa.ObjCClass;
import org.rococoa.Rococoa;


/**
 * A wrapper for an Apple event descriptor, what {@link NSAppleScript} hands its result back as.
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (umjammer)
 */
public abstract class NSAppleEventDescriptor extends NSObject {

    @SuppressWarnings("hiding")
    private static final _Class CLASS = Rococoa.createClass("NSAppleEventDescriptor", _Class.class);

    private interface _Class extends ObjCClass {
        NSAppleEventDescriptor nullDescriptor();
        NSAppleEventDescriptor descriptorWithString(String string);
        NSAppleEventDescriptor descriptorWithBoolean(boolean value);
        NSAppleEventDescriptor descriptorWithInt32(int value);
    }

    /** {@code typeNull} 'null' */
    public static final int typeNull = 0x6e756c6c;
    /** {@code typeUnicodeText} 'utxt' */
    public static final int typeUnicodeText = 0x75747874;

    public static NSAppleEventDescriptor nullDescriptor() {
        return CLASS.nullDescriptor();
    }

    public static NSAppleEventDescriptor descriptorWithString(String string) {
        return CLASS.descriptorWithString(string);
    }

    public static NSAppleEventDescriptor descriptorWithBoolean(boolean value) {
        return CLASS.descriptorWithBoolean(value);
    }

    public static NSAppleEventDescriptor descriptorWithInt32(int value) {
        return CLASS.descriptorWithInt32(value);
    }

    /** Original signature : <code>DescType descriptorType</code>, a four char code */
    public abstract int descriptorType();

    /** the contents coerced to text, null when they can not be */
    public abstract String stringValue();

    public abstract boolean booleanValue();

    public abstract int int32Value();

    /** the number of items of a list descriptor, 0 for any other */
    public abstract NSInteger numberOfItems();

    /** @param index one based */
    public abstract NSAppleEventDescriptor descriptorAtIndex(NSInteger index);
}
