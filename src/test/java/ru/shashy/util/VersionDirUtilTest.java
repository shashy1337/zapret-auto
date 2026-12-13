package ru.shashy.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VersionDirUtilTest {

    @TempDir
    Path baseDir;

    @Test
    void findLatestVersionDirPicksHighestNumericVersion() throws IOException {
        createVersionDirs("zapret-discord-youtube-1.9.0", "zapret-discord-youtube-2.0.0", "zapret-discord-youtube-2.0.10");

        Optional<Path> latest = VersionDirUtil.findLatestVersionDir(baseDir);

        assertTrue(latest.isPresent());
        assertEquals("zapret-discord-youtube-2.0.10", latest.get().getFileName().toString(),
                "numeric comparison must rank 2.0.10 above 2.0.9-style versions");
    }

    @Test
    void findLatestVersionDirIgnoresUnrelatedAndUnparseableDirs() throws IOException {
        createVersionDirs("zapret-discord-youtube-1.0.0", "some-other-folder", "zapret-discord-youtube-beta");

        Optional<Path> latest = VersionDirUtil.findLatestVersionDir(baseDir);

        assertTrue(latest.isPresent());
        assertEquals("zapret-discord-youtube-1.0.0", latest.get().getFileName().toString());
    }

    @Test
    void findLatestVersionDirReturnsEmptyForMissingOrEmptyBase() {
        assertTrue(VersionDirUtil.findLatestVersionDir(baseDir.resolve("nope")).isEmpty());
        assertTrue(VersionDirUtil.findLatestVersionDir(baseDir).isEmpty());
    }

    @Test
    void removeStaleVersionDirsKeepsOnlyLatestAndTouchesNothingElse() throws IOException {
        Path old = Files.createDirectories(baseDir.resolve("zapret-discord-youtube-1.0.0"));
        Files.writeString(old.resolve("service.bat"), "echo old");
        Path latest = Files.createDirectories(baseDir.resolve("zapret-discord-youtube-2.0.0"));
        Path unrelated = Files.createDirectories(baseDir.resolve("user-data"));
        Files.writeString(unrelated.resolve("keep.txt"), "important");

        VersionDirUtil.removeStaleVersionDirs(baseDir);

        assertFalse(Files.exists(old), "stale version directory must be removed recursively");
        assertTrue(Files.isDirectory(latest), "latest version directory must survive");
        assertTrue(Files.exists(unrelated.resolve("keep.txt")), "unrelated directories must not be touched");
    }

    @Test
    void removeStaleVersionDirsNeverDeletesUnparseableDirs() throws IOException {
        createVersionDirs("zapret-discord-youtube-1.0.0");
        Path weird = Files.createDirectories(baseDir.resolve("zapret-discord-youtube-nightly"));

        VersionDirUtil.removeStaleVersionDirs(baseDir);

        assertTrue(Files.isDirectory(weird), "unparseable version suffix must be treated as user data and kept");
    }

    @Test
    void removeStaleVersionDirsIsNoOpForMissingBase() {
        VersionDirUtil.removeStaleVersionDirs(baseDir.resolve("nope"));
        // no exception expected; nothing to assert beyond not blowing up
    }

    private Path createVersionDirs(String... names) throws IOException {
        Path created = null;
        for (String name : names) {
            created = Files.createDirectories(baseDir.resolve(name));
        }
        return created;
    }
}