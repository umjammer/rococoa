/*
 * Copyright (c) 2022 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package org.rococoa.cocoa.coreimage;

import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Pointer;

import org.rococoa.Foundation;
import org.rococoa.ObjCClass;
import org.rococoa.Rococoa;
import org.rococoa.Selector;
import org.rococoa.cocoa.coregraphics.CGRect;
import org.rococoa.cocoa.foundation.NSDictionary;
import org.rococoa.cocoa.foundation.NSInvocation;
import org.rococoa.cocoa.foundation.NSMethodSignature;
import org.rococoa.cocoa.foundation.NSObject;


/**
 * CIContext.
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (nsano)
 * @version 0.00 2022-09-04 nsano initial version <br>
 */
public abstract class CIContext extends NSObject {

    private static final _Class CLASS = Rococoa.createClass("CIContext",  _Class.class);

    private interface _Class extends ObjCClass {
        CIContext contextWithOptions(NSDictionary options);
    }

    public static CIContext contextWithOptions(NSDictionary options) {
        return CLASS.contextWithOptions(options);
    }

    /** */
    private static final Selector CREATE_CG_IMAGE_FROM_RECT = Foundation.selector("createCGImage:fromRect:");

    /**
     * Creates a Quartz 2D image from a region of a CoreImage image object.
     * <p>
     * The caller owns the result and has to {@code CGImageRelease} it.
     * <p>
     * Sent through an {@link NSInvocation} rather than declared as a message: {@code fromRect} is a
     * struct by value, and on aarch64 Rococoa hands those to {@code objc_msgSend} as plain
     * {@code Object} arguments, so the rect arrives garbled and the image comes back with a
     * nonsensical extent.
     */
    public Pointer /* CGImageRef */ createCGImage_fromRect(CIImage image, CGRect fromRect) {
        NSMethodSignature signature = methodSignatureForSelector(CREATE_CG_IMAGE_FROM_RECT);
        NSInvocation invocation = NSInvocation.invocationWithMethodSignature(signature);
        invocation.setSelector(CREATE_CG_IMAGE_FROM_RECT);

        Memory argument = new Memory(Native.POINTER_SIZE);
        argument.setNativeLong(0, image.id());
        invocation.setArgument_atIndex(argument, 2);
        fromRect.write(); // the invocation copies the rect out of the structure's own memory
        invocation.setArgument_atIndex(fromRect.getPointer(), 3);
        invocation.invokeWithTarget(id());

        Memory result = new Memory(Native.POINTER_SIZE);
        invocation.getReturnValue(result);
        return result.getPointer(0);
    }

    public abstract NSMethodSignature methodSignatureForSelector(Selector aSelector);
}
