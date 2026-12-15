package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.alliance;

import com.github.saphyra.apphub.api.feature.skyxplore.model.game.AllianceModel;
import com.github.saphyra.apphub.lib.common_util.converter.ConverterBase;
import com.github.saphyra.apphub.lib.common_util.converter.UuidConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@SuppressWarnings("ClassEscapesDefinedScope")
@Component
@RequiredArgsConstructor
public class AllianceConverter extends ConverterBase<AllianceEntity, Alliance> {
    private final UuidConverter uuidConverter;

    @Override
    protected AllianceEntity processDomainConversion(Alliance domain) {
        return AllianceEntity.builder()
            .allianceId(uuidConverter.convertDomain(domain.getAllianceId()))
            .gameId(uuidConverter.convertDomain(domain.getGameId()))
            .allianceName(domain.getAllianceName())
            .build();
    }

    @Override
    protected Alliance processEntityConversion(AllianceEntity entity) {
        return Alliance.builder()
            .allianceId(uuidConverter.convertEntity(entity.getAllianceId()))
            .gameId(uuidConverter.convertEntity(entity.getGameId()))
            .allianceName(entity.getAllianceName())
            .build();
    }

    public AllianceModel toModel(Alliance alliance) {
        return AllianceModel.builder()
            .allianceId(alliance.getAllianceId())
            .gameId(alliance.getGameId())
            .name(alliance.getAllianceName())
            .build();
    }
}
