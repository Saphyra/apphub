package com.github.saphyra.apphub.service.platform.monitoring.dao.metric_data;

import com.github.saphyra.apphub.api.platform.monitoring.model.MetricDataType;
import com.github.saphyra.apphub.lib.common_util.converter.UuidConverter;
import com.github.saphyra.apphub.lib.common_util.dao.AbstractDao;
import jakarta.annotation.Nullable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@Slf4j
class MetricDataDaoImpl extends AbstractDao<MetricDataEntity, MetricData, String, MetricDataRepository> implements MetricDataDao {
    private final UuidConverter uuidConverter;

    MetricDataDaoImpl(MetricDataConverter converter, MetricDataRepository repository, UuidConverter uuidConverter) {
        super(converter, repository);
        this.uuidConverter = uuidConverter;
    }

    @Override
    public void save(MetricData metricData) {
        if (metricData.getType() == MetricDataType.SECOND) {
            throw new IllegalArgumentException("SECOND precision metric data cannot be saved in this repository. Use SecondPrecisionMetricDataDao instead.");
        }

        super.save(metricData);
    }

    public void deleteByTimestampBefore(LocalDateTime expiration) {
        repository.deleteByExpirationBefore(expiration);
    }

    public List<MetricData> getByTypeBetween(MetricDataType type, LocalDateTime expirationStart, LocalDateTime expirationEnd) {
        return converter.convertEntity(repository.getByTypeBetween(type, expirationStart, expirationEnd));
    }

    public Collection<MetricData> getByTypeAndMetricIdInAndServiceBetween(MetricDataType type, Collection<UUID> metricIds, @Nullable String service, LocalDateTime start, LocalDateTime end) {
        return converter.convertEntity(repository.getByTypeAndMetricIdInAndServiceBetween(type, uuidConverter.convertDomain(metricIds), service, start, end));
    }

    public Optional<MetricData> findOldest(MetricDataType metricDataType) {
        return converter.convertEntity(repository.findFirstByTypeOrderByTimestampAsc(metricDataType));
    }

    public List<String> getServices() {
        return repository.getServices();
    }

    public List<UUID> getMetricIds() {
        return uuidConverter.convertEntity(repository.getMetricIds());
    }
}
