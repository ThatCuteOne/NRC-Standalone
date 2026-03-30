package com.thatcuteone.nrcStandalone.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.thatcuteone.nrcStandalone.Constants;
import lombok.Getter;
import lombok.NonNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class NoriskPack {
    @Getter
    public final String ID;
    @Getter
    private final String displayName;
    @Getter
    private final List<String> parentNoriskPacks;
    //TODO excludeMods
    @Getter
    public final Map<String ,NoriskMod> mods;
    public final List<String> assetPackIDs;
    public final boolean isExperimental;

    public NoriskPack(@NonNull String id, @NonNull String displayName, List<String> inheritsFrom, Map<String ,NoriskMod> mods, List<String> assetPackIDs, boolean isExperimental) {
        this.ID = id;
        this.displayName = displayName;
        this.parentNoriskPacks = inheritsFrom;
        this.mods = mods;
        this.assetPackIDs = assetPackIDs;
        this.isExperimental = isExperimental;
    }


    public static NoriskPack fromJson(JsonObject jsonObject,String packID) {
        try {
            String displayName = jsonObject.get("displayName").getAsString();
            Map<String ,NoriskMod> mods = new HashMap<>();
            for (JsonElement mod: jsonObject.getAsJsonArray("mods")) {
                NoriskMod parsedMod = NoriskMod.fromJson(mod.getAsJsonObject());
                if (parsedMod == null) continue;
                mods.put(parsedMod.getId(), parsedMod);
            }
            List<String> assetPacks = new ArrayList<>();
            for (JsonElement assetpack : jsonObject.getAsJsonArray("assets")) {
                assetPacks.add(assetpack.getAsString());
            }
            boolean experimental = jsonObject.get("isExperimental").getAsBoolean();

            JsonArray inheritsFromRaw = jsonObject.getAsJsonArray("parentNoriskPacks");
            List<String> inheritsFrom;
            if (inheritsFromRaw != null) {
                inheritsFrom = inheritsFromRaw.asList()
                        .stream()
                        .map(JsonElement::getAsString)
                        .collect(Collectors.toList());
            } else {
                inheritsFrom = null;
            }



            return new NoriskPack(
                    packID,
                    displayName,
                    inheritsFrom,
                    mods,
                    assetPacks,
                    experimental
            );

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }



    public void installPack(){

    };


}
