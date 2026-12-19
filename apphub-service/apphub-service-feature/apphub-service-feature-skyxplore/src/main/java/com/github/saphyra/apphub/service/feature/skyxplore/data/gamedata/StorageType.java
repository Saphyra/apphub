package com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Arrays;

public enum StorageType {
    CONTAINER, LIQUID, ENERGY, AMMUNITION, SPACESHIP, VEHICLE;

    @JsonCreator
    public static StorageType fromValue(String value) {
        return Arrays.stream(values())
            .filter(storageType -> storageType.name().equalsIgnoreCase(value))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException(String.format("StorageType cannot be parsed from %s.", value)));
    }
}
