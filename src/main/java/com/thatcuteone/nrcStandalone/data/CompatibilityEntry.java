package com.thatcuteone.nrcStandalone.data;

import lombok.Getter;

public class CompatibilityEntry {

    // Would love to make this an Enum
    @Getter
    private String minecraftVersion;
    @Getter
    private String modVersionIdentifier;

    public CompatibilityEntry(String mcVersion, String modVersion) {
        this.minecraftVersion = mcVersion;
        this.modVersionIdentifier = modVersion;
    }
}