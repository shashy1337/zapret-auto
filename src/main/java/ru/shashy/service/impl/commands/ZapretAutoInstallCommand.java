package ru.shashy.service.impl.commands;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParentCommand;
import ru.shashy.enums.ZapretEnum;
import ru.shashy.exceptions.NotFoundException;
import ru.shashy.util.EnvironmentUtil;
import ru.shashy.util.PathUtil;
import ru.shashy.util.VersionDirUtil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Command(name = "install", description = "install latest zapret release asset.")
public class ZapretAutoInstallCommand implements Runnable {

    @ParentCommand
    private ZapretAutoCLI cli;

    @Option(names = {"-d", "--dir"}, description = "Target directory to save zip")
    private String targetDir;

    /**
     * Downloads the release asset when missing, extracts it into the target
     * directory, removes superseded version directories and points the
     * {@code ZapretAuto} environment variable at the extracted directory.
     */
    @Override
    public void run() {
        try {
            Path targetDirPath = PathUtil.createAdditionalPathAndReturn(
                    targetDir,
                    ZapretEnum.ASSET_NAME.getName(),
                    ZapretEnum.ZAPRET_AUTO_NAME.getName()
            );
            if (!Files.isRegularFile(targetDirPath)) {
                cli.getDownloadZapretService().getLatest(targetDirPath)
                        .orElseThrow(() -> new NotFoundException("Failed to download latest release"));
            }
            Path parent = targetDirPath.getParent();
            cli.getZipService().unzip(targetDirPath, parent);
            Files.deleteIfExists(targetDirPath);
            VersionDirUtil.removeStaleVersionDirs(parent);
            EnvironmentUtil.createEnvironmentVariable(parent.getFileName().toString(), parent.toString());
        } catch (IOException e) {
            throw new IllegalStateException("Install failed: " + e.getMessage(), e);
        }
    }
}