package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import static com.github.saphyra.apphub.service.feature.skyxplore.common.DaoConstants.SCHEMA;
import static com.github.saphyra.apphub.service.feature.skyxplore.common.DaoConstants.TABLE_PLAYER;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@Table(schema = SCHEMA, name = TABLE_PLAYER)
class PlayerEntity {
    @Id
    private String playerId;
    private String gameId;
    private String userId;
    private String allianceId;
    private String playerName;
    private boolean ai;
}
