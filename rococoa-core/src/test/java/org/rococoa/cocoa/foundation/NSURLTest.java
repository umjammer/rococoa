/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package org.rococoa.cocoa.foundation;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.rococoa.Rococoa;
import org.rococoa.test.RococoaTestCase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


/**
 * NSURLTest.
 *
 * @author <a href="mailto:umjammer@gmail.com">Naohide Sano</a> (umjammer)
 * @version 0.00 2022/01/24 umjammer initial version <br>
 * @see "https://www.titanwolf.org/Network/q/efacb857-5744-469d-ad0a-60ac06d61c73/y"
 */
class NSURLTest extends RococoaTestCase {

    /** the finder colour label index of red */
    static final int RED = 6;

    @TempDir
    Path dir;

    NSURL url;

    @BeforeEach
    void setup() throws Exception {
        Path file = Files.writeString(dir.resolve("rococoa.txt"), "rococoa");
        url = NSURL.fileURLWithPath(file.toString());
    }

    int labelNumber() {
        return Rococoa.cast(url.getResourceValue(NSURL.NSURLLabelNumberKey), NSNumber.class).intValue();
    }

    @Test
    void testTags() {
        assertEquals(List.of(), url.getTags());

        url.setTags(List.of("Red", "rococoa"));
        assertEquals(List.of("Red", "rococoa"), url.getTags());

        url.setTags(List.of("rococoa"));
        assertEquals(List.of("rococoa"), url.getTags());

        url.setTags(List.of());
        assertEquals(List.of(), url.getTags());
    }

    @Test
    void testColorLabel() {
        // a colour label is a tag whose name carries the colour index
        url.setTags(List.of("Red\n" + RED));
        assertEquals(RED, labelNumber());
        // the colour index is not part of the name that comes back
        assertEquals(List.of("Red"), url.getTags());

        url.setTags(List.of());
        assertEquals(0, labelNumber());
    }

    @Test
    void testComment() {
        assertNull(url.getComment());

        url.setComment("hello rococoa");
        assertEquals("hello rococoa", url.getComment());
        assertTrue(url.listExtendedAttributes().contains(NSURL.FINDER_COMMENT_XATTR));

        // the finder stores the comment as a property list, not as plain bytes
        byte[] raw = url.getExtendedAttribute(NSURL.FINDER_COMMENT_XATTR);
        assertEquals("bplist00", new String(raw, 0, 8, StandardCharsets.US_ASCII));

        url.setComment("さようなら");
        assertEquals("さようなら", url.getComment());

        url.setComment(null);
        assertNull(url.getComment());
        // removing something that is not there is not an error
        url.setComment(null);
    }

    @Test
    void testResourceValue() {
        assertEquals("rococoa.txt", Rococoa.cast(url.getResourceValue(NSURL.NSURLNameKey), NSString.class).toString());
        assertEquals(7, Rococoa.cast(url.getResourceValue(NSURL.NSURLFileSizeKey), NSNumber.class).intValue());

        // an unknown key is not an error, the value is just not there
        assertNull(url.getResourceValue("NoSuchKey"));
        assertThrows(IllegalStateException.class, () -> NSURL.URLWithString("https://example.com/").getComment());
    }
}
