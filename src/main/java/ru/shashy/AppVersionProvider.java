package ru.shashy;

import picocli.CommandLine;

/**
 * Reports the CLI version dynamically from the jar manifest
 * ({@code Implementation-Version}, injected by maven-shade-plugin),
 * so it never drifts from the actual build version.
 */
public class AppVersionProvider implements CommandLine.IVersionProvider {

    private static final String DEV_VERSION = "dev";

    @Override
    public String[] getVersion() {
        String version = AppVersionProvider.class.getPackage().getImplementationVersion();
        return new String[]{version != null ? version : DEV_VERSION};
    }
}