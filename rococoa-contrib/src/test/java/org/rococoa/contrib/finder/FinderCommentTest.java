/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package org.rococoa.contrib.finder;

import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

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
import static org.junit.jupiter.api.Assertions.assertTrue;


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
        file = Files.writeString(dir.resolve("(一般コミック) [Vavi] rococoa 第01巻.zip"), "rococoa");
    }

    @Test
    void testAppleScript() {
        assertEquals("rococoa \"quoted\" \\", NSAppleScript.scriptWithSource("return " + NSAppleScript.quote("rococoa \"quoted\" \\")).execute().stringValue());
        NSAppleScript.ScriptException e = assertThrows(NSAppleScript.ScriptException.class, () -> NSAppleScript.scriptWithSource("error \"boom\" number 42").execute());
        assertEquals("boom (42)", e.getMessage());
        assertEquals(42, e.errorNumber());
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

    /** e.g. a google drive jsr-203 path "/Books/..." is no file the Finder knows */
    @Test
    void testNotLocalFile() throws Exception {
        try (FileSystem zip = FileSystems.newFileSystem(dir.resolve("rococoa.zip"), Map.of("create", "true"))) {
            Path inZip = Files.writeString(zip.getPath("/rococoa.txt"), "rococoa");
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> FinderComment.getComment(inZip));
            assertTrue(e.getMessage().startsWith("not a local file: jar:"), e.getMessage());
            assertThrows(IllegalArgumentException.class, () -> FinderComment.setComment(inZip, "x"));
        }
    }
}
