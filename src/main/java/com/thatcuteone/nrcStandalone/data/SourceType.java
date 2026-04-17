package com.thatcuteone.nrcStandalone.data;

import lombok.Getter;

public enum SourceType {
    MODRINTH("modrinth"),
    MAVEN("maven"),
    URL("url");
    @Getter
    private final String value;
    SourceType(String value) {
        this.value = value;
    }
    public static SourceType fromValue(String value) {
        for (SourceType type : SourceType.values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("No enum constant with value: " + value);
    }
}
