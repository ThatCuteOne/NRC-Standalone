package com.thatcuteone.nrcStandalone;

import lombok.Getter;
import net.fabricmc.loader.api.FabricLoader;

import java.net.URI;
import java.nio.file.Path;

public class Constants {
    @Getter
    private final static URI noriskURI = URI.create("https://api.norisk.gg/api/v1/");
    @Getter
    private final static Path noriskModsFolder = FabricLoader.getInstance().getGameDir().resolve("NRCmods");
    @Getter
    private final static Path indexFileLocation = noriskModsFolder.resolve(".nrc_index.json");

    @Getter
    private final static String gameVersion = FabricLoader.getInstance().getRawGameVersion();


    //TODO make this configurable
    @Getter
    private final static int concurrentNetworkOperations = 20;
}
