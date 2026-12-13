package ru.shashy;

import picocli.CommandLine;
import ru.shashy.config.AppConfig;
import ru.shashy.service.impl.AutoClientWindowsShortcutImpl;
import ru.shashy.service.impl.DownloadZapretServiceImpl;
import ru.shashy.service.impl.VBSServiceImpl;
import ru.shashy.service.impl.ZipServiceImpl;
import ru.shashy.service.impl.commands.ZapretAutoCLI;

public class ZapretAutoClientApp {

    private static final AppConfig APP_CONFIG = new AppConfig();

    public static void main(String[] args) {
        var downloadService = new DownloadZapretServiceImpl(APP_CONFIG.getObjectMapper(), APP_CONFIG.getHttpClient());
        var zipService = new ZipServiceImpl();

        var vbsService = new VBSServiceImpl();
        var autoClientShortcut = new AutoClientWindowsShortcutImpl(vbsService);

        CommandLine commandLine = new CommandLine(new ZapretAutoCLI(downloadService, zipService, autoClientShortcut));
        // Print a single clean [ERROR] line instead of a full stack trace; honor IExitCodeGenerator codes
        commandLine.setExecutionExceptionHandler((ex, cmd, parseResult) -> {
            Throwable root = ex;
            while (root.getCause() != null && root.getMessage() == null) {
                root = root.getCause();
            }
            System.err.printf("[ERROR] %s%n", root.getMessage() != null ? root.getMessage() : ex.toString());
            return ex instanceof CommandLine.IExitCodeGenerator generator ? generator.getExitCode() : 1;
        });

        int exitCode = commandLine.execute(args);
        System.exit(exitCode);
    }
}