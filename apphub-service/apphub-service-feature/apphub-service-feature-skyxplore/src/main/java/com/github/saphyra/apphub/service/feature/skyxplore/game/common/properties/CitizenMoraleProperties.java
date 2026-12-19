package com.github.saphyra.apphub.service.feature.skyxplore.game.common.properties;

import lombok.Data;

@Data
public class CitizenMoraleProperties {
    private int workEfficiencyDropUnder;
    private double minEfficiency;
    private double moralePerWorkPoints;
    private int regenPerTick;
    private int minRestTicks;
    private int restingMoraleLimit;
    private int exhaustedMorale;
    private int exhaustedRestTicks;
}
