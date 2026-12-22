/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package vavi.net.fuse.jnrfuse;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.HashMap;

import ru.serce.jnrfuse.ErrorCodes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;


/**
 * "refused" and "not found" must be distinguished.
 * (no mount needed)
 */
class GetattrErrorTest {

    @TempDir
    Path tmp;

    @Test
    void test1() throws Exception {
        JavaNioFileFS fuse = new JavaNioFileFS(tmp.getFileSystem(), new HashMap<>());

        assertEquals(-ErrorCodes.ENOENT(), fuse.getattr(tmp.resolve("none").toString(), null));

        Path dir = Files.createDirectory(tmp.resolve("dir"));
        Files.setPosixFilePermissions(dir, PosixFilePermissions.fromString("---------"));
        try {
            assertEquals(-ErrorCodes.EACCES(), fuse.getattr(dir.resolve("file").toString(), null));
        } finally {
            Files.setPosixFilePermissions(dir, PosixFilePermissions.fromString("rwx------"));
        }
    }
}
