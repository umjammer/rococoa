/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package org.rococoa.cocoa.foundation;

import org.rococoa.ObjCClass;
import org.rococoa.ObjCObjectByReference;
import org.rococoa.Rococoa;


/**
 * Converts between property lists and their binary or XML representation.
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (umjammer)
 */
public abstract class NSPropertyListSerialization extends NSObject {

    @SuppressWarnings("hiding")
    private static final _Class CLASS = Rococoa.createClass("NSPropertyListSerialization", _Class.class);

    /** NSPropertyListFormat */
    public static final NSUInteger NSPropertyListOpenStepFormat = new NSUInteger(1);
    /** NSPropertyListFormat */
    public static final NSUInteger NSPropertyListXMLFormat_v1_0 = new NSUInteger(100);
    /** NSPropertyListFormat */
    public static final NSUInteger NSPropertyListBinaryFormat_v1_0 = new NSUInteger(200);

    /** NSPropertyListMutabilityOptions */
    public static final NSUInteger NSPropertyListImmutable = new NSUInteger(0);

    private interface _Class extends ObjCClass {
        /**
         * Original signature : <code>NSData* dataWithPropertyList(id, NSPropertyListFormat, NSPropertyListWriteOptions, NSError**)</code>
         */
        NSData dataWithPropertyList_format_options_error(NSObject plist, NSUInteger format, NSUInteger opt, ObjCObjectByReference error);

        /**
         * Original signature : <code>id propertyListWithData(NSData*, NSPropertyListReadOptions, NSPropertyListFormat*, NSError**)</code>
         */
        NSObject propertyListWithData_options_format_error(NSData data, NSUInteger opt, NSUIntegerByReference format, ObjCObjectByReference error);
    }

    /**
     * Serializes a property list, in the given format.
     *
     * @throws IllegalStateException the property list is invalid
     */
    public static NSData dataWithPropertyList(NSObject plist, NSUInteger format) {
        ObjCObjectByReference error = new ObjCObjectByReference();
        NSData data = CLASS.dataWithPropertyList_format_options_error(plist, format, new NSUInteger(0), error);
        if (data == null) {
            throw new IllegalStateException(NSError.messageOf(error));
        }
        return data;
    }

    /**
     * Deserializes a property list, whatever format it is in.
     *
     * @throws IllegalStateException the data is not a property list
     */
    public static NSObject propertyListWithData(NSData data) {
        ObjCObjectByReference error = new ObjCObjectByReference();
        NSUIntegerByReference format = new NSUIntegerByReference();
        NSObject plist = CLASS.propertyListWithData_options_format_error(data, NSPropertyListImmutable, format, error);
        if (plist == null) {
            throw new IllegalStateException(NSError.messageOf(error));
        }
        return plist;
    }
}
