package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.alliance;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import static com.github.saphyra.apphub.service.feature.skyxplore.common.DaoConstants.SCHEMA;
import static com.github.saphyra.apphub.service.feature.skyxplore.common.DaoConstants.TABLE_ALLIANCE;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@Table(schema = SCHEMA, name = TABLE_ALLIANCE)
class AllianceEntity {
    @Id
    private String allianceId;
    private String gameId;
    private String allianceName;
}
