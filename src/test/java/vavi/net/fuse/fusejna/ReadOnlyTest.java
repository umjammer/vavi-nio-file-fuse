/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package vavi.net.fuse.fusejna;

import java.net.URI;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.util.HashMap;

import net.fusejna.ErrorCodes;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


/**
 * Writing operations on a read only file system must return an error code, not throw.
 * (no mount needed)
 */
class ReadOnlyTest {

    @Test
    void test1() throws Exception {
        FileSystem fs = FileSystems.getFileSystem(URI.create("jrt:/"));
        assertTrue(fs.isReadOnly());
        JavaNioFileFS fuse = new JavaNioFileFS(fs, new HashMap<>());

        int expected = -ErrorCodes.EROFS();
        assertEquals(expected, fuse.create("/modules/x", null, null));
        assertEquals(expected, fuse.mkdir("/modules/x", null));
        assertEquals(expected, fuse.rename("/modules/java.base", "/modules/x"));
        assertEquals(expected, fuse.rmdir("/modules/java.base"));
        assertEquals(expected, fuse.unlink("/modules/java.base"));

        assertArrayEquals(new String[] {"-o", "ro"}, fuse.getOptions());
    }
}
