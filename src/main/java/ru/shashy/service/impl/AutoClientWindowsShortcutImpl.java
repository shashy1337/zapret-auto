package ru.shashy.service.impl;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import ru.shashy.enums.ZapretEnum;
import ru.shashy.service.AutoClientShortcut;
import ru.shashy.service.VBSService;
import ru.shashy.util.EnvironmentUtil;
import ru.shashy.util.PathUtil;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RequiredArgsConstructor
public class AutoClientWindowsShortcutImpl implements AutoClientShortcut {

    private static final String SHORTCUT_FILE_NAME = "Zapret.lnk";
    private static final String STARTUP_LAUNCHER_NAME = "zapret-startup.vbs";

    private final VBSService vbsService;

    @Override
    public void create(@NonNull String sourceFilePath) {
        createShortcut(sourceFilePath, PathUtil.getWindowsStartUpPath());
    }

    @Override
    public void delete() {
        try {
            Path shortcutDir = Paths.get(PathUtil.getWindowsStartUpPath());
            Path shortcutPath = shortcutDir.resolve(SHORTCUT_FILE_NAME);
            if (Files.deleteIfExists(shortcutPath)) {
                System.out.printf("[INFO] Successfully deleted shortcut: %s%n", shortcutPath);
            } else {
                System.out.printf("[INFO] Shortcut not found: %s%n", shortcutPath);
            }
        } catch (IOException e) {
            System.out.printf("[ERROR] Could not delete shortcut: %s (%s)%n",
                    Paths.get(PathUtil.getWindowsStartUpPath()).resolve(SHORTCUT_FILE_NAME),
                    e.getMessage());
        }
    }

    private void createShortcut(@NonNull String sourceFilePath, @NonNull String shortcutTargetDir) {
        try {
            File sourceFile = requireExistingRegularFile(sourceFilePath);
            Path resolvedTarget = resolveShortcutTarget(sourceFile.toPath().toAbsolutePath().normalize());

            Path shortcutDir = Paths.get(shortcutTargetDir);
            Path shortcutPath = shortcutDir.resolve(SHORTCUT_FILE_NAME);

            String vbsCode = """
                    Set wsObj = WScript.CreateObject("WScript.Shell")
                    scPath = "%s"
                    Set scObj = wsObj.CreateShortcut(scPath)
                    scObj.TargetPath = "%s"
                    scObj.WorkingDirectory = "%s"
                    scObj.Save
                    """.formatted(
                    vbsEscape(shortcutPath.toString()),
                    vbsEscape(resolvedTarget.toString()),
                    vbsEscape(resolvedTarget.getParent() != null ? resolvedTarget.getParent().toString() : "")
            );

            vbsService.createTempVBS(vbsCode);
            System.out.printf("[INFO] Successfully created shortcut: %s -> %s%n", shortcutPath, resolvedTarget);
        } catch (FileNotFoundException e) {
            System.out.printf("[ERROR] File not found: %s%n", sourceFilePath);
        }
    }

    /**
     * If the source file lives inside a version-specific directory of the zapret
     * install dir, points the shortcut at a stable launcher script instead, so it
     * keeps working after {@code update} replaces the version directory.
     */
    private Path resolveShortcutTarget(@NonNull Path sourceFile) {
        String zapretDir = tryGetZapretDir();
        if (zapretDir == null || zapretDir.isBlank()) {
            return sourceFile;
        }
        Path base = Paths.get(zapretDir).toAbsolutePath().normalize();
        Path relativized;
        try {
            relativized = base.relativize(sourceFile);
        } catch (IllegalArgumentException e) {
            return sourceFile;
        }
        if (relativized.getNameCount() < 2
                || !relativized.getName(0).toString().startsWith(ZapretEnum.VERSION_DIR_PREFIX.getName())) {
            return sourceFile;
        }
        Path launcher = writeStartupLauncher(base, relativized);
        return launcher != null ? launcher : sourceFile;
    }

    /**
     * Returns the zapret install directory from the environment variable, or
     * {@code null} when it is not set yet so callers can fall back to a direct
     * shortcut.
     */
    private String tryGetZapretDir() {
        try {
            return EnvironmentUtil.getEnvironmentVariable(ZapretEnum.ZAPRET_AUTO_NAME.getName());
        } catch (RuntimeException e) {
            return null;
        }
    }

    /**
     * Writes {@code zapret-startup.vbs} into the install dir. At runtime it resolves
     * the newest version directory and launches the selected bat from there, so the
     * startup shortcut survives updates.
     */
    private Path writeStartupLauncher(@NonNull Path baseDir, @NonNull Path relativizedSource) {
        StringBuilder relBat = new StringBuilder();
        for (int i = 1; i < relativizedSource.getNameCount(); i++) {
            if (!relBat.isEmpty()) {
                relBat.append('\\');
            }
            relBat.append(relativizedSource.getName(i));
        }
        String prefix = ZapretEnum.VERSION_DIR_PREFIX.getName();
        try {
            Path launcher = baseDir.resolve(STARTUP_LAUNCHER_NAME);
            String vbsCode = """
                    Option Explicit
                    Dim fso, shell, baseDir, relBat, latestPath, latestTime, folder
                    Set fso = CreateObject("Scripting.FileSystemObject")
                    Set shell = CreateObject("WScript.Shell")
                    baseDir = "%s"
                    relBat = "%s"
                    latestPath = ""
                    latestTime = 0
                    For Each folder In fso.GetFolder(baseDir).SubFolders
                        If LCase(Left(folder.Name, %d)) = "%s" Then
                            If folder.LastWriteTime > latestTime Then
                                latestTime = folder.LastWriteTime
                                latestPath = folder.Path
                            End If
                        End If
                    Next
                    If latestPath <> "" And fso.FileExists(latestPath & "\\" & relBat) Then
                        shell.Run Chr(34) & latestPath & "\\" & relBat & Chr(34), 1, False
                    Else
                        WScript.Echo "zapret launcher: no version directory containing " & Chr(34) & relBat & Chr(34) & " found"
                    End If
                    """.formatted(
                    vbsEscape(baseDir.toString()),
                    vbsEscape(relBat.toString()),
                    prefix.length(),
                    vbsEscape(prefix.toLowerCase())
            );
            Files.writeString(launcher, vbsCode, Charset.defaultCharset());
            System.out.printf("[INFO] Source is inside a version directory; shortcut will use stable launcher: %s%n", launcher);
            return launcher;
        } catch (IOException e) {
            System.err.printf("[WARN] Could not write startup launcher: %s%n", e.getMessage());
            return null;
        }
    }

    private static File requireExistingRegularFile(@NonNull String filePath) throws FileNotFoundException {
        File f = new File(filePath);
        if (!(f.exists() && f.isFile())) {
            throw new FileNotFoundException("File not found: " + filePath);
        }
        return f;
    }

    private static String vbsEscape(String s) {
        return s.replace("\"", "\"\"");
    }
}