package ru.shashy.service.impl.commands;

import picocli.CommandLine.Command;
import picocli.CommandLine.ParentCommand;
import ru.shashy.enums.ZapretEnum;
import ru.shashy.exceptions.NotFoundException;
import ru.shashy.util.EnvironmentUtil;
import ru.shashy.util.PathUtil;
import ru.shashy.util.VersionDirUtil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Command(name = "update", description = "Update zapret asset.")
public class ZapretAutoUpdateCommand implements Runnable {

    @ParentCommand
    private ZapretAutoCLI cli;

    @Override
    public void run() {
        try {
            String zapretPath = EnvironmentUtil.getEnvironmentVariable(ZapretEnum.ZAPRET_AUTO_NAME.getName());
            Path targetUpdate = PathUtil.createAdditionalPathAndReturn(zapretPath, ZapretEnum.ASSET_NAME.getName());
            Path zipPath = cli.getDownloadZapretService().getLatest(targetUpdate).orElseThrow(
                    () -> new NotFoundException("Failed to download latest release")
            );
            cli.getZipService().unzip(zipPath, Path.of(zapretPath));
            Files.deleteIfExists(targetUpdate);
            VersionDirUtil.removeStaleVersionDirs(Path.of(zapretPath));
        } catch (IOException e) {
            throw new IllegalStateException("Update failed: " + e.getMessage(), e);
        }
    }
}