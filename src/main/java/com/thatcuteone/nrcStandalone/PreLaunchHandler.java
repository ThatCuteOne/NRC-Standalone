package com.thatcuteone.nrcStandalone;

import lombok.extern.slf4j.Slf4j;
import settingdust.preloading_tricks.api.ModCandidatesManager;
import settingdust.preloading_tricks.api.PreloadingEntrypoint;
import settingdust.preloading_tricks.api.PreloadingTricksCallbacks;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Slf4j
public class PreLaunchHandler implements PreloadingEntrypoint {

    public PreLaunchHandler() {
        // Register the callback in the constructor instead of static block
        PreloadingTricksCallbacks.COLLECT_MOD_CANDIDATES.register((context) -> {
            try {
                performEarlyProcessing(context);
            } catch (InterruptedException | IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    private static void performEarlyProcessing(ModCandidatesManager manager) throws InterruptedException, IOException {
        // Anything we need to do before the game starts
        // open a window and get the nrc pack from user
        //String selected = Window.showDropdownAndWait();
        //log.info("Selected '{}' Noriskclient pack",selected);
        //NRCInstaller.getInstance().installNRCPack(selected);

        //IMappingProvider mappings = loadMappings();

        var directory = Constants.getNoriskModsFolder();
            try (DirectoryStream<Path> files = Files.newDirectoryStream(directory, "*.jar")) {
                files.forEach(file -> {
                    log.info(file.toString());
                    manager.add(file);
                });
            }



//        List<Path> modFileList = NRCInstaller.getInstance().getLocalModFiles(Constants.getNoriskModsFolder());
//        for (Path mod : modFileList) {
//            log.info("Adding {} to modloader", mod.getFileName().toString());
//            modCandidatesManager.add(mod);
//        }
    }
}