/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package org.rococoa.contrib.finder;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import org.rococoa.cocoa.foundation.NSAppleEventDescriptor;
import org.rococoa.cocoa.foundation.NSAppleScript;
import org.rococoa.cocoa.foundation.NSURL;
import org.rococoa.test.RococoaTestCase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


/**
 * FinderCommentTest.
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (umjammer)
 */
class FinderCommentTest extends RococoaTestCase {

    @TempDir
    Path dir;

    Path file;

    @BeforeEach
    void setup() throws Exception {
        file = Files.writeString(dir.resolve("rococoa.txt"), "rococoa");
    }

    @Test
    void testAppleScript() {
        assertEquals("rococoa \"quoted\" \\", NSAppleScript.scriptWithSource("return " + NSAppleScript.quote("rococoa \"quoted\" \\")).execute().stringValue());
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> NSAppleScript.scriptWithSource("error \"boom\" number 42").execute());
        assertEquals("boom (42)", e.getMessage());
    }

    /** needs the Finder and the Automation permission, so not on ci */
    @Test
    @EnabledIfSystemProperty(named = "vavi.test", matches = "ide")
    void testComment() {
        assertEquals("", FinderComment.getComment(file));

        FinderComment.setComment(file, "hello \"rococoa\"");
        assertEquals("hello \"rococoa\"", FinderComment.getComment(file));
        // the finder writes the extended attribute spotlight reads too
        assertEquals("hello \"rococoa\"", NSURL.fileURLWithPath(file.toString()).getComment());

        FinderComment.setComment(file, "さようなら");
        assertEquals("さようなら", FinderComment.getComment(file));

        FinderComment.setComment(file, null);
        assertEquals("", FinderComment.getComment(file));
    }

    @Test
    void testNoSuchFile() {
        assertThrows(IllegalArgumentException.class, () -> FinderComment.getComment(dir.resolve("nothing")));
    }
}
