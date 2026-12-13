package ru.shashy.service;

import lombok.NonNull;

import java.io.IOException;
import java.nio.file.Path;

public interface ZipService {

    /**
     * Extracts the given zip archive into {@code targetPath}.
     *
     * @throws IOException if extraction fails; callers must not assume success otherwise
     */
    void unzip(@NonNull Path zipFilePath, @NonNull Path targetPath) throws IOException;

}