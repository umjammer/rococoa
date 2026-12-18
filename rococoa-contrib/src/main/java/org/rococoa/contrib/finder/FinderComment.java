/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package org.rococoa.contrib.finder;

import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;

import org.rococoa.cocoa.foundation.NSAppleEventDescriptor;
import org.rococoa.cocoa.foundation.NSAppleScript;

import static org.rococoa.cocoa.foundation.NSAppleScript.quote;


/**
 * Reads and writes the Finder comment ("Get Info" &gt; Comments) of a file.
 * <p>
 * {@link org.rococoa.cocoa.foundation.NSURL#setComment(String)} only writes the
 * {@code com.apple.metadata:kMDItemFinderComment} extended attribute, which Spotlight reads but
 * the Finder does not, the Finder keeps its own copy in {@code .DS_Store}. Asking the Finder
 * itself to change the comment updates both, so that is what this class does.
 * <p>
 * The first use asks the user to allow this process to control the Finder (Automation).
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (umjammer)
 */
public final class FinderComment {

    private FinderComment() {
    }

    /**
     * AppleScript that binds {@code f} to the path as a file url.
     * <p>
     * Not {@code as alias}: that goes through an HFS ({@code "Volume:dir:file"}) path, which
     * the Finder does not need, it resolves a file url as is.
     *
     * @throws IllegalArgumentException the path is not a file of the local file system
     */
    private static String item(Path path) {
        // e.g. a path of a google drive jsr-203 file system, "/Books/..." means nothing to the Finder
        if (path.getFileSystem() != FileSystems.getDefault()) {
            throw new IllegalArgumentException("not a local file: " + path.toUri()
                    + ", resolve it against the local mount point, e.g. ~/GoogleDrive/My Drive");
        }
        if (!Files.exists(path)) {
            throw new IllegalArgumentException("no such file: " + path);
        }
        return "set f to POSIX file " + quote(path.toAbsolutePath().toString()) + "\n";
    }

    /**
     * The Finder comment of the file.
     *
     * @param path a path of the local (default) file system
     * @return an empty string when it has none
     * @throws IllegalArgumentException the file does not exist, or is not a local one
     * @throws NSAppleScript.ScriptException the Finder refused, e.g. Automation was not allowed
     */
    public static String getComment(Path path) {
        NSAppleEventDescriptor result = NSAppleScript.scriptWithSource(
                item(path) + "tell application \"Finder\" to get comment of item f").execute();
        String comment = result.stringValue();
        return comment == null ? "" : comment;
    }

    /**
     * Replaces the Finder comment of the file.
     *
     * @param path a path of the local (default) file system
     * @param comment null or an empty string removes the comment
     * @throws IllegalArgumentException the file does not exist, or is not a local one
     * @throws NSAppleScript.ScriptException the Finder refused, e.g. Automation was not allowed
     */
    public static void setComment(Path path, String comment) {
        NSAppleScript.scriptWithSource(
                item(path) + "tell application \"Finder\" to set comment of item f to " + quote(comment == null ? "" : comment)).execute();
    }
}
