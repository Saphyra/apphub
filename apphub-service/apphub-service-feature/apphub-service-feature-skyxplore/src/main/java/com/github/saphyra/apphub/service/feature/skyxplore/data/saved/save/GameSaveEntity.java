package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.save;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import static com.github.saphyra.apphub.service.feature.skyxplore.common.DaoConstants.SCHEMA;
import static com.github.saphyra.apphub.service.feature.skyxplore.common.DaoConstants.TABLE_GAME_SAVE;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@Table(schema = SCHEMA, name = TABLE_GAME_SAVE)
class GameSaveEntity {
    @Id
    private String gameSaveId;
    private String userId;
    private String gameId;
    private String savedAt;
    private String storedFileId;
}
