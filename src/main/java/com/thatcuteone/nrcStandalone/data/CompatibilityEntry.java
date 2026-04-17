package com.thatcuteone.nrcStandalone.data;

import lombok.Getter;

public class CompatibilityEntry {

    @Getter
    // Would love to make this an Enum
    private String minecraftVersion;
    @Getter
    private String modVersionIdentifier;
    @Getter
    private ModSource modSourceOverride;

    public CompatibilityEntry(String mcVersion, String modVersion,ModSource modSource) {
        this.minecraftVersion = mcVersion;
        this.modVersionIdentifier = modVersion;
        this.modSourceOverride = modSource;
    }

    public CompatibilityEntry(String mcVersion, String modVersion) {
        this.minecraftVersion = mcVersion;
        this.modVersionIdentifier = modVersion;
    }
}