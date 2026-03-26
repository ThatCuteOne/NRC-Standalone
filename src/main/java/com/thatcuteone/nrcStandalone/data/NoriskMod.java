package com.thatcuteone.nrcStandalone.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.extern.slf4j.Slf4j;
import net.fabricmc.loader.api.FabricLoader;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
@Slf4j
public class NoriskMod {
    private String id;
    private String displayName;
    private ModSource source;
    private Map<String, CompatibilityEntry> compatibility;

    public NoriskMod(String id, String displayName, ModSource source, Map<String, CompatibilityEntry> compatibilityEntryMap) {
        this.id = id;
        this.displayName = displayName;
        this.source = source;
        this.compatibility = compatibilityEntryMap;
    }

    public static NoriskMod fromJson(JsonObject jsonObject) {
        try {
            String id = jsonObject.get("id").getAsString();
            String displayName = jsonObject.get("displayName").getAsString();
            JsonObject jsonSourceObj = jsonObject.get("source").getAsJsonObject();
            ModSource source ;
            String sourceType = jsonSourceObj.get("type").getAsString();
            if (Objects.equals(SourceType.MODRINTH.getValue(), sourceType)) {
                // make modrinth source obj
                source = ModrinthSource.fromJson(jsonSourceObj);

            } else if (Objects.equals(SourceType.MAVEN.getValue(), sourceType)) {
                // make maven source obj
                source = MavenSource.fromJson(jsonSourceObj);
            } else {
                return null;
            }

            Map<String,CompatibilityEntry> compatibilityEntryMap = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry : jsonObject.get("compatibility").getAsJsonObject().asMap().entrySet()) {

                if (entry.getValue().getAsJsonObject().get("fabric") == null) continue;

                compatibilityEntryMap.put(
                        entry.getKey(),
                        new CompatibilityEntry(
                                entry.getKey(),
                                entry.getValue().getAsJsonObject().get("fabric").getAsJsonObject().get("identifier").toString()
                        )
                );
            }
            return new NoriskMod(
                    id,
                    displayName,
                    source,
                    compatibilityEntryMap

            );

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}
