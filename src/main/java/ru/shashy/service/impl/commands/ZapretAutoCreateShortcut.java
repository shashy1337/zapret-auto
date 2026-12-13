package ru.shashy.service.impl.commands;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParentCommand;

@Command(name = "create-shortcut", description = "Create windows shortcut in windows StartUp folder.")
public class ZapretAutoCreateShortcut implements Runnable {

    @ParentCommand
    private ZapretAutoCLI cli;

    @Option(names = {"-p", "--path"}, required = true,
            description = "Path to the file (e.g. zapret bat/exe) the shortcut should point to")
    private String shortcutPath;

    @Override
    public void run() {
        cli.getAutoClientShortcut().create(shortcutPath);
        System.out.println("[INFO] Shortcut create: OK");
    }
}