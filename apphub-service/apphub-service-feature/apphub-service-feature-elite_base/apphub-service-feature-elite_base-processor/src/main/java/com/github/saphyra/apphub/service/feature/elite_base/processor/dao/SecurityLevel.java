package com.github.saphyra.apphub.service.feature.elite_base.processor.dao;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

import static io.micrometer.common.util.StringUtils.isBlank;

@RequiredArgsConstructor
public enum SecurityLevel {
    ANARCHY("$GAlAXY_MAP_INFO_state_anarchy;"),
    LOW("$SYSTEM_SECURITY_low;"),
    MEDIUM("$SYSTEM_SECURITY_medium;"),
    HIGH("$SYSTEM_SECURITY_high;"),
    LOW_CRIMINAL("$GALAXY_MAP_SECURITY_low_criminal;"),
    MEDIUM_CRIMINAL("$GALAXY_MAP_SECURITY_medium_criminal;"),
    HIGH_CRIMINAL("$GALAXY_MAP_SECURITY_high_criminal;"),
    ;

    @Getter
    private final String value;

    public static SecurityLevel parse(String in) {
        if (isBlank(in)) {
            return null;
        }

        return Arrays.stream(values())
            .filter(allegiance -> allegiance.value.equalsIgnoreCase(in))
            .findAny()
            .orElseThrow(() -> new IllegalArgumentException("Could not parse " + in + " to " + SecurityLevel.class.getSimpleName()));
    }
}
