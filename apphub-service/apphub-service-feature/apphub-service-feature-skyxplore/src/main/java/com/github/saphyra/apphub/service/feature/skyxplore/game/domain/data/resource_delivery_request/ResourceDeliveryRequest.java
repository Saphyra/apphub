package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.resource_delivery_request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.extern.jackson.Jacksonized;

import java.util.UUID;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Jacksonized
public class ResourceDeliveryRequest {
    private final UUID resourceDeliveryRequestId;
    private final UUID reservedStorageId;
}
