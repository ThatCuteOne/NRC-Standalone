package com.thatcuteone.nrcStandalone;

import lombok.Getter;
import net.fabricmc.loader.api.FabricLoader;

import java.net.URI;
import java.nio.file.Path;

public class Constants {
    @Getter
    private final static URI noriskURI = URI.create("https://api.norisk.gg/api/v1/");
    @Getter
    private final static URI mojangSessionServerURI = URI.create("https://sessionserver.mojang.com/");
    @Getter
    private final static URI noriskCDNURI = URI.create("https://cdn.norisk.gg/");
    @Getter
    private final static Path noriskModsFolder = FabricLoader.getInstance().getGameDir().resolve("NRCmods");
    @Getter
    private final static Path indexFileLocation = noriskModsFolder.resolve(".nrc_index.json");

    @Getter
    private final static String gameVersion = FabricLoader.getInstance().getRawGameVersion();
    // TODO Replace with our own custom folder and load it ourselves to get around the limitation that the assets are  always on top of the resoucepacks
    @Getter
    private final static Path assetDir = FabricLoader.getInstance().getGameDir().resolve("NoRiskClient/assets");

    //TODO make this configurable
    @Getter
    private final static int concurrentNetworkOperations = 20;
}
