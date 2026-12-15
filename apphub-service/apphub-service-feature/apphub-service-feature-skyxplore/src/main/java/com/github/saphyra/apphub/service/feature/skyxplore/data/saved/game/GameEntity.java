package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import static com.github.saphyra.apphub.service.feature.skyxplore.common.DaoConstants.SCHEMA;
import static com.github.saphyra.apphub.service.feature.skyxplore.common.DaoConstants.TABLE_GAME;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@Table(schema = SCHEMA, name = TABLE_GAME)
class GameEntity {
    @Id
    private String gameId;
    private String host;
    private String name;
    private Boolean markedForDeletion;
    private String markedForDeletionAt;
}
