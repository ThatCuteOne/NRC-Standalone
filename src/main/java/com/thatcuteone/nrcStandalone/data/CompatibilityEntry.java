package com.thatcuteone.nrcStandalone.data;

import lombok.Getter;

public class CompatibilityEntry {

    @Getter
    // Would love to make this an Enum
    private String minecraftVersion;
    @Getter
    private String modVersionIdentifier;

    @Getter
    private ModSource source;

    public boolean isEmpty() {
        if (source == null && modVersionIdentifier == null && minecraftVersion == null) return true;
        return false;
    }

    public CompatibilityEntry(String mcVersion, String modVersion, ModSource modSource) {
        this.minecraftVersion = mcVersion;
        this.modVersionIdentifier = modVersion;
        this.source = modSource;
    }
}