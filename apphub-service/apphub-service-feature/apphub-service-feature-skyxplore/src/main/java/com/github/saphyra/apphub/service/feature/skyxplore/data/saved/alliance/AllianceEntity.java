package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.alliance;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

//TODO implement
@Entity
class AllianceEntity {
    @Id
    private String allianceId;
    private String allianceName;
    private String members; // List<PlayerId>
}
