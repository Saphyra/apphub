package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.stored_resource;

import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ContainerType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NonNull;
import lombok.extern.jackson.Jacksonized;

import java.util.UUID;

@Data
@AllArgsConstructor
@Builder
@Jacksonized
public class StoredResource {
    @NonNull
    private final UUID storedResourceId;

    @NonNull
    private final UUID location;

    @NonNull
    private UUID containerId;

    @NonNull
    private  ContainerType containerType;

    @NonNull
    private final String dataId;

    private UUID allocatedBy;

    @NonNull
    private Integer amount;

    public void decreaseAmount(int amount) {
        this.amount -= amount;
    }

    public void increaseAmount(int amount) {
        this.amount += amount;
    }
}
