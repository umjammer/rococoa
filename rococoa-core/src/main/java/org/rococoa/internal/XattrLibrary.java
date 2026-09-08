/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package org.rococoa.internal;

import java.util.Map;

import com.sun.jna.Library;
import com.sun.jna.Native;


/**
 * JNA Library for the BSD extended attribute calls declared in {@code <sys/xattr.h>}.
 * <p>
 * Those are what Finder metadata such as tags ({@code com.apple.metadata:_kMDItemUserTags})
 * and the comment ({@code com.apple.metadata:kMDItemFinderComment}) is actually stored in.
 * <p>
 * DON'T ADD methods, this class is internal use only.
 */
public interface XattrLibrary extends Library {

    XattrLibrary INSTANCE = Native.load("System", XattrLibrary.class,
            Map.of(Library.OPTION_STRING_ENCODING, "UTF-8"));

    /** don't follow symbolic links */
    int XATTR_NOFOLLOW = 0x0001;
    /** set the value, fail if attr already exists */
    int XATTR_CREATE = 0x0002;
    /** set the value, fail if attr does not exist */
    int XATTR_REPLACE = 0x0004;

    /** {@code ssize_t getxattr(const char *, const char *, void *, size_t, u_int32_t, int)} */
    long getxattr(String path, String name, byte[] value, long size, int position, int options);

    /** {@code int setxattr(const char *, const char *, const void *, size_t, u_int32_t, int)} */
    int setxattr(String path, String name, byte[] value, long size, int position, int options);

    /** {@code int removexattr(const char *, const char *, int)} */
    int removexattr(String path, String name, int options);

    /** {@code ssize_t listxattr(const char *, char *, size_t, int)} */
    long listxattr(String path, byte[] namebuf, long size, int options);
}
