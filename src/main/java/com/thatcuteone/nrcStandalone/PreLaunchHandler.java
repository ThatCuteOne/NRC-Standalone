package com.thatcuteone.nrcStandalone;

import com.thatcuteone.nrcStandalone.auth.NRCAuthenticator;
import com.thatcuteone.nrcStandalone.installer.NRCInstaller;
import lombok.extern.slf4j.Slf4j;
import net.fabricmc.loader.api.FabricLoader;
import settingdust.preloading_tricks.api.ModCandidatesManager;
import settingdust.preloading_tricks.api.PreloadingEntrypoint;
import settingdust.preloading_tricks.api.PreloadingTricksCallbacks;

import me.djtheredstoner.devauth.common.DevAuth;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

@Slf4j
public class PreLaunchHandler implements PreloadingEntrypoint {

    public PreLaunchHandler() {
        // Register the callback in the constructor instead of static block
        PreloadingTricksCallbacks.COLLECT_MOD_CANDIDATES.register((context) -> {
            try {
                performEarlyProcessing(context);
            } catch (InterruptedException | IOException | ExecutionException | TimeoutException e) {
                throw new RuntimeException(e);
            }
        });
    }

    private static void performEarlyProcessing(ModCandidatesManager manager) throws InterruptedException, IOException, ExecutionException, TimeoutException {
        // Anything we need to do before the game starts
        // open a window and get the nrc pack from user

        // don't try to auth in dev as it won't work anyway due to noriskclient doing bullshit with accounts
        if (!FabricLoader.getInstance().isDevelopmentEnvironment()) {
            handleAuth();
        } else {
            log.info("Dev environment detected skipping auth for now");
        }

        String selected = Window.showDropdownAndWait();
        log.info("Selected '{}' Noriskclient pack",selected);
        NRCInstaller.getInstance().installNRCPack(selected);

        List<Path> modFileList = NRCInstaller.getInstance().getLocalModFiles(Constants.getNoriskModsFolder());
        for (Path mod : modFileList) {
            log.info("Adding {} to modloader", mod.getFileName().toString());
            manager.add(mod);
        }
    }

    private static NRCAuthenticator.NRCUser getUserFromRunArgs(String[] runArgs) {
        String name = null;
        String profileID = null;
        String token = null;

        for (int i = 0; i < runArgs.length; i++) {
            log.info(runArgs[i]);
            String arg = runArgs[i];

            if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
                // Dev Auth workaround
                if (arg.startsWith("--accessToken=")) {
                    token = arg.substring("--accessToken=".length());
                } else if (arg.startsWith("--username=")) {
                    name = arg.substring("--username=".length());
                } else if (arg.startsWith("--uuid=")) {
                    profileID = arg.substring("--uuid=".length());
                }

            } else {
                // default fabric run args
                if ("--accessToken".equals(arg) && i + 1 < runArgs.length) token = runArgs[i + 1];
                if ("--username".equals(arg) && i + 1 < runArgs.length) name = runArgs[i + 1];
                if ("--uuid".equals(arg) && i + 1 < runArgs.length) profileID = runArgs[i + 1];
            }
        }

        return new NRCAuthenticator.NRCUser(
                token,
                name,
                profileID

        );
    }
    private static void handleAuth() {
        String[] args = FabricLoader.getInstance().getLaunchArguments(false);

        // TODO/ maybe this will work in the future
        // make auth work in dev environment
        if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
            log.info("Detected DEV enviroment using DevAuth");
            System.setProperty("devauth.enabled","true");
            System.setProperty("devauth.account","main");
            DevAuth auth = new DevAuth();
            args = auth.processArguments(args);
            //System.setProperty("devauth.enabled","false");
        }

        // auth nrc
        NRCAuthenticator authenticator = new NRCAuthenticator(getUserFromRunArgs(args));
        try {
            authenticator.authenticate();
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }

    }

}