package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@Table(schema = "skyxplore_game", name = "game")
class GameEntity {
    @Id
    private String gameId;
    private String host;
    private String name;
    private Boolean markedForDeletion;
    private String markedForDeletionAt;
}
