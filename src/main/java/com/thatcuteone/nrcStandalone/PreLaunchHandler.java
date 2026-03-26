package com.thatcuteone.nrcStandalone;

import com.thatcuteone.nrcStandalone.installer.NRCInstaller;
import lombok.extern.slf4j.Slf4j;
import settingdust.preloading_tricks.api.ModCandidatesManager;
import settingdust.preloading_tricks.api.PreloadingEntrypoint;
import settingdust.preloading_tricks.api.PreloadingTricksCallbacks;


@Slf4j
public class PreLaunchHandler implements PreloadingEntrypoint {
    static {
        PreloadingTricksCallbacks.COLLECT_MOD_CANDIDATES.register((context) -> {
            try {
                performEarlyProcessing(context);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
    }
    private static void performEarlyProcessing(ModCandidatesManager modCandidatesManager) throws InterruptedException {
        String selected = Window.showDropdownAndWait();
        log.info("Selected '{}' Noriskclient pack",selected);
        NRCInstaller.getInstance().installNRCPack(selected);
    }
}
