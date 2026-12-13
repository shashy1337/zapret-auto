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

    @Override
    public void run() {
        try {
            Path targetDirPath = PathUtil.createAdditionalPathAndReturn(
                    targetDir,
                    ZapretEnum.ASSET_NAME.getName(),
                    ZapretEnum.ZAPRET_AUTO_NAME.getName()
            );
            // Download the asset first if it was not fetched by the `download` command
            if (!Files.isRegularFile(targetDirPath)) {
                cli.getDownloadZapretService().getLatest(targetDirPath)
                        .orElseThrow(() -> new NotFoundException("Failed to download latest release"));
            }
            Path parent = targetDirPath.getParent();
            // Throws on failure so we never delete the zip or set a broken env var
            cli.getZipService().unzip(targetDirPath, parent);
            Files.deleteIfExists(targetDirPath);
            VersionDirUtil.removeStaleVersionDirs(parent);
            // The env var must point to the extracted directory (used by `update`), not the deleted zip
            EnvironmentUtil.createEnvironmentVariable(parent.getFileName().toString(), parent.toString());
        } catch (IOException e) {
            throw new IllegalStateException("Install failed: " + e.getMessage(), e);
        }
    }
}