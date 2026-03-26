package com.thatcuteone.nrcStandalone.data;

import lombok.Getter;

public enum SourceType {
    MODRINTH("modrinth"),
    MAVEN("maven");
    @Getter
    private final String value;
    SourceType(String value) {
        this.value = value;
    }
}
