package ru.shashy.util;

import lombok.NonNull;
import lombok.experimental.UtilityClass;
import ru.shashy.enums.ZapretEnum;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Helpers for the version-specific directories inside the zapret install dir
 * (e.g. {@code ZapretAuto/zapret-discord-youtube-2.0.0/}).
 */
@UtilityClass
public class VersionDirUtil {

    /**
     * Finds the newest version directory under {@code baseDir} by comparing
     * the numeric versions embedded in directory names. Directories whose
     * suffix is not a parseable version are ignored.
     */
    public Optional<Path> findLatestVersionDir(@NonNull Path baseDir) {
        if (!Files.isDirectory(baseDir)) {
            return Optional.empty();
        }
        try (Stream<Path> dirs = Files.list(baseDir)) {
            return dirs.filter(Files::isDirectory)
                    .filter(d -> isVersionDir(d.getFileName().toString()))
                    .max((a, b) -> compareVersions(
                            parseVersion(a.getFileName().toString()).orElseThrow(),
                            parseVersion(b.getFileName().toString()).orElseThrow()));
        } catch (IOException e) {
            System.err.printf("[WARN] Could not list version directories in %s: %s%n", baseDir, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Best-effort removal of all version directories under {@code baseDir}
     * except the newest one. Unparseable or unrelated directories are never
     * touched; individual failures are logged but do not abort the cleanup.
     */
    public void removeStaleVersionDirs(@NonNull Path baseDir) {
        Optional<Path> latest = findLatestVersionDir(baseDir);
        if (latest.isEmpty()) {
            return;
        }
        try (Stream<Path> dirs = Files.list(baseDir)) {
            dirs.filter(Files::isDirectory)
                    .filter(d -> isVersionDir(d.getFileName().toString()))
                    .filter(d -> !d.equals(latest.get()))
                    .forEach(stale -> {
                        try {
                            deleteRecursively(stale);
                            System.out.printf("[INFO] Removed stale version directory: %s%n", stale);
                        } catch (IOException e) {
                            System.err.printf("[WARN] Could not remove stale version directory %s: %s%n",
                                    stale, e.getMessage());
                        }
                    });
        } catch (IOException e) {
            System.err.printf("[WARN] Could not list version directories in %s: %s%n", baseDir, e.getMessage());
        }
    }

    private static boolean isVersionDir(@NonNull String dirName) {
        return parseVersion(dirName).isPresent();
    }

    /**
     * Parses the numeric version suffix of a version directory name
     * (e.g. {@code zapret-discord-youtube-2.0.0} -> {@code [2, 0, 0]}),
     * or returns an empty optional for anything else.
     */
    private static Optional<int[]> parseVersion(@NonNull String dirName) {
        if (!dirName.startsWith(ZapretEnum.VERSION_DIR_PREFIX.getName())) {
            return Optional.empty();
        }
        String suffix = dirName.substring(ZapretEnum.VERSION_DIR_PREFIX.getName().length());
        String[] parts = suffix.split("\\.");
        if (parts.length == 0) {
            return Optional.empty();
        }
        int[] numbers = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                numbers[i] = Integer.parseInt(parts[i].trim());
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        }
        return Optional.of(numbers);
    }

    /**
     * Lexicographic numeric comparison of version parts; longer versions win
     * when one is a prefix of the other ({@code 2.0.10 > 2.0.9}).
     */
    private static int compareVersions(@NonNull int[] a, @NonNull int[] b) {
        for (int i = 0; i < Math.min(a.length, b.length); i++) {
            if (a[i] != b[i]) {
                return Integer.compare(a[i], b[i]);
            }
        }
        return Integer.compare(a.length, b.length);
    }

    private static void deleteRecursively(@NonNull Path dir) throws IOException {
        List<Path> paths;
        try (Stream<Path> walk = Files.walk(dir)) {
            paths = walk.sorted(Comparator.reverseOrder()).toList();
        }
        for (Path path : paths) {
            Files.deleteIfExists(path);
        }
    }
}