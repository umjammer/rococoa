/*
 * Copyright (c) 2002-2009 David Kocher. All rights reserved.
 *
 * http://cyberduck.ch/
 *
 * This program is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 2 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * Bug fixes, suggestions and comments should be sent to:
 * dkocher@cyberduck.ch
 */

package org.rococoa.cocoa.foundation;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.sun.jna.LastErrorException;
import com.sun.jna.Native;
import org.rococoa.ObjCClass;
import org.rococoa.ObjCObjectByReference;
import org.rococoa.Rococoa;
import org.rococoa.internal.XattrLibrary;


/// <i>native declaration : :15</i>
public abstract class NSURL extends NSObject {

    @SuppressWarnings("hiding")
    private static final _Class CLASS = org.rococoa.Rococoa.createClass("NSURL", _Class.class);

    public static NSURL URLWithString(String URLString) {
        return CLASS.URLWithString(URLString);
    }

    public static NSURL fileURLWithPath(String URLString) {
        return CLASS.fileURLWithPath(URLString);
    }

    private interface _Class extends ObjCClass {
        /**
         * Original signature : <code>fileURLWithPath(NSString*, BOOL)</code><br>
         * <i>native declaration : :28</i>
         */
        NSURL fileURLWithPath_isDirectory(String path, boolean isDir);

        /**
         * Original signature : <code>fileURLWithPath(String*)</code><br>
         * Better to use fileURLWithPath:isDirectory: if you know if the path is a file vs directory, as it saves an i/o.<br>
         * <i>native declaration : :29</i>
         */
        NSURL fileURLWithPath(String path);

        /**
         * Original signature : <code>URLWithString(String*)</code><br>
         * <i>native declaration : :34</i>
         */
        NSURL URLWithString(String URLString);

        /**
         * Original signature : <code>URLWithString(String*, NSURL*)</code><br>
         * <i>native declaration : :35</i>
         */
        NSURL URLWithString_relativeToURL(String URLString, NSURL baseURL);
    }

    /**
     * Convenience initializers<br>
     * Original signature : <code>initWithScheme(String*, String*, String*)</code><br>
     * <i>native declaration : :24</i>
     */
    public abstract NSURL initWithScheme_host_path(String scheme, String host, String path);

    /**
     * Original signature : <code>initFileURLWithPath(String*, BOOL)</code><br>
     * <i>native declaration : :25</i>
     */
    public abstract NSURL initFileURLWithPath_isDirectory(String path, boolean isDir);

    /**
     * Original signature : <code>initFileURLWithPath(String*)</code><br>
     * Better to use initFileURLWithPath:isDirectory: if you know if the path is a file vs directory, as it saves an i/o.<br>
     * <i>native declaration : :26</i>
     */
    public abstract NSURL initFileURLWithPath(String path);

    /**
     * These methods expect their string arguments to contain any percent escape codes that are necessary<br>
     * Original signature : <code>initWithString(String*)</code><br>
     * <i>native declaration : :32</i>
     */
    public abstract NSURL initWithString(String URLString);

    /**
     * Original signature : <code>initWithString(String*, NSURL*)</code><br>
     * It is an error for URLString to be nil<br>
     * <i>native declaration : :33</i>
     */
    public abstract NSURL initWithString_relativeToURL(String URLString, NSURL baseURL);

    /**
     * Original signature : <code>String* absoluteString()</code><br>
     * <i>native declaration : :37</i>
     */
    public abstract String absoluteString();

    /**
     * Original signature : <code>String* relativeString()</code><br>
     * The relative portion of a URL.  If baseURL is nil, or if the receiver is itself absolute, this is the same as absoluteString<br>
     * <i>native declaration : :38</i>
     */
    public abstract String relativeString();

    /**
     * Original signature : <code>NSURL* baseURL()</code><br>
     * may be nil.<br>
     * <i>native declaration : :39</i>
     */
    public abstract NSURL baseURL();

    /**
     * Original signature : <code>NSURL* absoluteURL()</code><br>
     * if the receiver is itself absolute, this will return self.<br>
     * <i>native declaration : :40</i>
     */
    public abstract NSURL absoluteURL();

    /**
     * Any URL is composed of these two basic pieces.  The full URL would be the concatenation of [myURL scheme], ':', [myURL resourceSpecifier]<br>
     * Original signature : <code>String* scheme()</code><br>
     * <i>native declaration : :43</i>
     */
    public abstract String scheme();

    /**
     * Original signature : <code>String* resourceSpecifier()</code><br>
     * <i>native declaration : :44</i>
     */
    public abstract String resourceSpecifier();

    /**
     * If the URL conforms to rfc 1808 (the most common form of URL), the following accessors will return the various components; otherwise they return nil.  The litmus test for conformance is as recommended in RFC 1808 - whether the first two characters of resourceSpecifier is @"//".  In all cases, they return the component's value after resolving the receiver against its base URL.<br>
     * Original signature : <code>String* host()</code><br>
     * <i>native declaration : :47</i>
     */
    public abstract String host();

    /**
     * Original signature : <code>NSNumber* port()</code><br>
     * <i>native declaration : :48</i>
     */
    public abstract NSNumber port();

    /**
     * Original signature : <code>String* user()</code><br>
     * <i>native declaration : :49</i>
     */
    public abstract String user();

    /**
     * Original signature : <code>String* password()</code><br>
     * <i>native declaration : :50</i>
     */
    public abstract String password();

    /**
     * Original signature : <code>String* path()</code><br>
     * <i>native declaration : :51</i>
     */
    public abstract String path();

    /**
     * Original signature : <code>String* fragment()</code><br>
     * <i>native declaration : :52</i>
     */
    public abstract String fragment();

    /**
     * Original signature : <code>String* parameterString()</code><br>
     * <i>native declaration : :53</i>
     */
    public abstract String parameterString();

    /**
     * Original signature : <code>String* query()</code><br>
     * <i>native declaration : :54</i>
     */
    public abstract String query();

    /**
     * Original signature : <code>String* relativePath()</code><br>
     * The same as path if baseURL is nil<br>
     * <i>native declaration : :55</i>
     */
    public abstract String relativePath();

    /**
     * Original signature : <code>BOOL isFileURL()</code><br>
     * Whether the scheme is file:; if [myURL isFileURL] is YES, then [myURL path] is suitable for input into NSFileManager or NSPathUtilities.<br>
     * <i>native declaration : :57</i>
     */
    public abstract boolean isFileURL();

    /**
     * Original signature : <code>NSURL* standardizedURL()</code><br>
     * <i>native declaration : :59</i>
     */
    public abstract NSURL standardizedURL();

    /**
     * Original signature : <code>NSData* resourceDataUsingCache(BOOL)</code><br>
     * Blocks to load the data if necessary.  If shouldUseCache is YES, then if an equivalent URL has already been loaded and cached, its resource data will be returned immediately.  If shouldUseCache is NO, a new load will be started<br>
     * <i>from NSURLLoading native declaration : :84</i>
     */
    public abstract NSData resourceDataUsingCache(boolean shouldUseCache);

    /*
     * <i>from NSURLLoading native declaration : :85</i><br>
     * Conversion Error : /// Original signature : <code>void loadResourceDataNotifyingClient(null, BOOL)</code><br>
     * - (void)loadResourceDataNotifyingClient:(null)client usingCache:(BOOL)shouldUseCache; // Starts an asynchronous load of the data, registering delegate to receive notification.  Only one such background load can proceed at a time.<br>
     *  (Argument client cannot be converted)
     */

    /**
     * Original signature : <code>propertyForKey(String*)</code><br>
     * <i>from NSURLLoading native declaration : :86</i>
     */
    public abstract NSObject propertyForKey(String propertyKey);

    /**
     * These attempt to write the given arguments for the resource specified by the URL; they return success or failure<br>
     * Original signature : <code>BOOL setResourceData(NSData*)</code><br>
     * <i>from NSURLLoading native declaration : :89</i>
     */
    public abstract boolean setResourceData(NSData data);

    /**
     * The array of tag names. Read-write, value type {@link NSArray} of {@link NSString}.
     *
     * @see #getTags()
     * @see #setTags(List)
     */
    public static final String NSURLTagNamesKey = "NSURLTagNamesKey";

    /** The label number assigned to the resource. Read-write, value type {@link NSNumber}. */
    public static final String NSURLLabelNumberKey = "NSURLLabelNumberKey";

    /** The user-visible label text. Read-only, value type {@link NSString}. */
    public static final String NSURLLocalizedLabelKey = "NSURLLocalizedLabelKey";

    /** The resource name provided by the file system. Read-write, value type {@link NSString}. */
    public static final String NSURLNameKey = "NSURLNameKey";

    /** Localized or extension-hidden name as displayed to users. Read-only, value type {@link NSString}. */
    public static final String NSURLLocalizedNameKey = "NSURLLocalizedNameKey";

    /** True for regular files. Read-only, value type {@link NSNumber} boolean. */
    public static final String NSURLIsRegularFileKey = "NSURLIsRegularFileKey";

    /** True for directories. Read-only, value type {@link NSNumber} boolean. */
    public static final String NSURLIsDirectoryKey = "NSURLIsDirectoryKey";

    /** True for resources normally not displayed to users. Read-write, value type {@link NSNumber} boolean. */
    public static final String NSURLIsHiddenKey = "NSURLIsHiddenKey";

    /** Total file size in bytes. Read-only, value type {@link NSNumber}. */
    public static final String NSURLFileSizeKey = "NSURLFileSizeKey";

    /** The time the resource was created. Read-write, value type {@link NSDate}. */
    public static final String NSURLCreationDateKey = "NSURLCreationDateKey";

    /** The time the resource content was last modified. Read-write, value type {@link NSDate}. */
    public static final String NSURLContentModificationDateKey = "NSURLContentModificationDateKey";

    /**
     * The name of the extended attribute the Finder keeps its comment in.
     *
     * @see #getComment()
     * @see #setComment(String)
     */
    public static final String FINDER_COMMENT_XATTR = "com.apple.metadata:kMDItemFinderComment";

    /**
     * Original signature : <code>BOOL getResourceValue(id*, NSString*, NSError**)</code><br>
     * <i>from NSURLPathUtilities native declaration</i>
     */
    public abstract boolean getResourceValue_forKey_error(ObjCObjectByReference value, String key, ObjCObjectByReference error);

    /**
     * Original signature : <code>BOOL setResourceValue(id, NSString*, NSError**)</code><br>
     * <i>from NSURLPathUtilities native declaration</i>
     */
    public abstract boolean setResourceValue_forKey_error(NSObject value, String key, ObjCObjectByReference error);

    /**
     * Original signature : <code>void removeAllCachedResourceValues()</code><br>
     * <i>from NSURLPathUtilities native declaration</i>
     */
    public abstract void removeAllCachedResourceValues();

    /**
     * Reads a resource value of this file url.
     *
     * @param key one of the {@code NSURL*Key} constants of this class
     * @return null when the resource has no value for that key
     * @throws IllegalStateException the value could not be read
     */
    public NSObject getResourceValue(String key) {
        ObjCObjectByReference value = new ObjCObjectByReference();
        ObjCObjectByReference error = new ObjCObjectByReference();
        // the value is only filled in when the call succeeds, so ask before looking at it
        if (!getResourceValue_forKey_error(value, key, error)) {
            throw new IllegalStateException(NSError.messageOf(error));
        }
        return value.getValueAs(NSObject.class);
    }

    /**
     * Writes a resource value of this file url.
     *
     * @param key one of the {@code NSURL*Key} constants of this class
     * @param value null removes the value
     * @throws IllegalStateException the value could not be written
     */
    public void setResourceValue(String key, NSObject value) {
        ObjCObjectByReference error = new ObjCObjectByReference();
        if (!setResourceValue_forKey_error(value, key, error)) {
            throw new IllegalStateException(NSError.messageOf(error));
        }
        // the just written value would otherwise be served from the cache
        removeAllCachedResourceValues();
    }

    /**
     * The Finder tag names of this file url, an empty list when it has none.
     *
     * @throws IllegalStateException the tags could not be read
     */
    public List<String> getTags() {
        NSObject value = getResourceValue(NSURLTagNamesKey);
        List<String> results = new ArrayList<>();
        if (value != null) {
            NSArray array = Rococoa.cast(value, NSArray.class);
            for (int i = 0; i < array.count(); i++) {
                results.add(Rococoa.cast(array.objectAtIndex(i), NSString.class).toString());
            }
        }
        return results;
    }

    /**
     * Replaces the Finder tag names of this file url.
     * <p>
     * Color labels are tags too. To colour the file in the Finder, append a newline and the
     * colour index to the name, e.g. {@code "Red\n6"}; {@link #getTags()} reports the name alone.
     *
     * @param tags an empty list removes all tags
     * @throws IllegalStateException the tags could not be written
     */
    public void setTags(List<String> tags) {
        NSMutableArray array = NSMutableArray.arrayWithCapacity(tags.size());
        for (String tag : tags) {
            array.addObject(NSString.stringWithString(tag));
        }
        setResourceValue(NSURLTagNamesKey, array);
    }

    /**
     * The Finder comment of this file url, null when it has none.
     * <p>
     * The comment lives in the {@value #FINDER_COMMENT_XATTR} extended attribute, as a
     * property list holding a single string, which is what the Finder reads and writes.
     *
     * @throws IllegalStateException the extended attribute could not be read
     */
    public String getComment() {
        byte[] value = getExtendedAttribute(FINDER_COMMENT_XATTR);
        if (value == null) {
            return null;
        }
        NSObject plist = NSPropertyListSerialization.propertyListWithData(NSData.dataWithBytes(value));
        return Rococoa.cast(plist, NSString.class).toString();
    }

    /**
     * Replaces the Finder comment of this file url.
     *
     * @param comment null removes the comment
     * @throws IllegalStateException the extended attribute could not be written
     */
    public void setComment(String comment) {
        if (comment == null) {
            removeExtendedAttribute(FINDER_COMMENT_XATTR);
            return;
        }
        NSData data = NSPropertyListSerialization.dataWithPropertyList(NSString.stringWithString(comment),
                NSPropertyListSerialization.NSPropertyListBinaryFormat_v1_0);
        setExtendedAttribute(FINDER_COMMENT_XATTR, data.getBytes());
    }

    /**
     * The names of the extended attributes of this file url.
     *
     * @throws IllegalStateException the names could not be read
     */
    public List<String> listExtendedAttributes() {
        String path = pathOfFileURL();
        long size = XattrLibrary.INSTANCE.listxattr(path, null, 0, 0);
        if (size < 0) {
            throw new IllegalStateException(xattrFailure("listxattr", path, null));
        }
        byte[] buffer = new byte[(int) size];
        size = XattrLibrary.INSTANCE.listxattr(path, buffer, buffer.length, 0);
        if (size < 0) {
            throw new IllegalStateException(xattrFailure("listxattr", path, null));
        }
        List<String> results = new ArrayList<>();
        int start = 0;
        // the buffer holds NUL terminated names, one after another
        for (int i = 0; i < size; i++) {
            if (buffer[i] == 0) {
                results.add(new String(buffer, start, i - start, StandardCharsets.UTF_8));
                start = i + 1;
            }
        }
        return results;
    }

    /**
     * Reads an extended attribute of this file url.
     *
     * @param name e.g. {@value #FINDER_COMMENT_XATTR}
     * @return null when this file has no such attribute
     * @throws IllegalStateException the attribute could not be read
     */
    public byte[] getExtendedAttribute(String name) {
        String path = pathOfFileURL();
        long size = XattrLibrary.INSTANCE.getxattr(path, name, null, 0, 0, 0);
        if (size < 0) {
            if (Native.getLastError() == ENOATTR) {
                return null;
            }
            throw new IllegalStateException(xattrFailure("getxattr", path, name));
        }
        byte[] value = new byte[(int) size];
        size = XattrLibrary.INSTANCE.getxattr(path, name, value, value.length, 0, 0);
        if (size < 0) {
            if (Native.getLastError() == ENOATTR) {
                return null;
            }
            throw new IllegalStateException(xattrFailure("getxattr", path, name));
        }
        return value;
    }

    /**
     * Writes an extended attribute of this file url, replacing any current value.
     *
     * @param name e.g. {@value #FINDER_COMMENT_XATTR}
     * @throws IllegalStateException the attribute could not be written
     */
    public void setExtendedAttribute(String name, byte[] value) {
        String path = pathOfFileURL();
        if (XattrLibrary.INSTANCE.setxattr(path, name, value, value.length, 0, 0) != 0) {
            throw new IllegalStateException(xattrFailure("setxattr", path, name));
        }
    }

    /**
     * Removes an extended attribute of this file url, doing nothing when it is not there.
     *
     * @param name e.g. {@value #FINDER_COMMENT_XATTR}
     * @throws IllegalStateException the attribute could not be removed
     */
    public void removeExtendedAttribute(String name) {
        String path = pathOfFileURL();
        if (XattrLibrary.INSTANCE.removexattr(path, name, 0) != 0 && Native.getLastError() != ENOATTR) {
            throw new IllegalStateException(xattrFailure("removexattr", path, name));
        }
    }

    /** {@code ENOATTR}, the attribute is not there. */
    private static final int ENOATTR = 93;

    private String pathOfFileURL() {
        if (!isFileURL()) {
            throw new IllegalStateException("not a file url: " + absoluteString());
        }
        return path();
    }

    private static String xattrFailure(String function, String path, String name) {
        String message = function + " failed for " + path + (name == null ? "" : " [" + name + "]");
        return message + ": " + new LastErrorException(Native.getLastError()).getMessage();
    }
}
