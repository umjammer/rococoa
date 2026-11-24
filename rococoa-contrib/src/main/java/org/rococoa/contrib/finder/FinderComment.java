/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package org.rococoa.contrib.finder;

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

    /** the AppleScript reference to the Finder item of the path */
    private static String item(Path path) {
        if (!Files.exists(path)) {
            throw new IllegalArgumentException("no such file: " + path);
        }
        return "(POSIX file " + quote(path.toAbsolutePath().toString()) + " as alias)";
    }

    /**
     * The Finder comment of the file.
     *
     * @return an empty string when it has none
     * @throws IllegalArgumentException the file does not exist
     * @throws IllegalStateException the Finder refused, e.g. Automation was not allowed
     */
    public static String getComment(Path path) {
        NSAppleEventDescriptor result = NSAppleScript.scriptWithSource(
                "tell application \"Finder\" to get comment of " + item(path)).execute();
        String comment = result.stringValue();
        return comment == null ? "" : comment;
    }

    /**
     * Replaces the Finder comment of the file.
     *
     * @param comment null or an empty string removes the comment
     * @throws IllegalArgumentException the file does not exist
     * @throws IllegalStateException the Finder refused, e.g. Automation was not allowed
     */
    public static void setComment(Path path, String comment) {
        NSAppleScript.scriptWithSource(
                "tell application \"Finder\" to set comment of " + item(path) + " to " + quote(comment == null ? "" : comment)).execute();
    }
}
