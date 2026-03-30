package com.thatcuteone.nrcStandalone;

import com.thatcuteone.nrcStandalone.installer.NRCInstaller;
import lombok.extern.slf4j.Slf4j;
import settingdust.preloading_tricks.api.ModCandidatesManager;
import settingdust.preloading_tricks.api.PreloadingEntrypoint;
import settingdust.preloading_tricks.api.PreloadingTricksCallbacks;

import java.io.IOException;


@Slf4j
public class PreLaunchHandler implements PreloadingEntrypoint {
    static {
        PreloadingTricksCallbacks.COLLECT_MOD_CANDIDATES.register((context) -> {
            try {
                performEarlyProcessing(context);
            } catch (InterruptedException | IOException e) {
                throw new RuntimeException(e);
            }
        });
    }
    private static void performEarlyProcessing(ModCandidatesManager modCandidatesManager) throws InterruptedException, IOException {
        // Anything we need todo before the game starts
        // open a window and get the nrc pack from user
        String selected = Window.showDropdownAndWait();
        log.info("Selected '{}' Noriskclient pack",selected);
        NRCInstaller.getInstance().installNRCPack(selected);

        //modCandidatesManager.addAll(Constants.getNoriskModsFolder().);

    }
}
