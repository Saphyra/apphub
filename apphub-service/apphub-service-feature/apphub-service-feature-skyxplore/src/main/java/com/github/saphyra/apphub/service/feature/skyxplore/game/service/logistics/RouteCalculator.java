package com.github.saphyra.apphub.service.feature.skyxplore.game.service.logistics;

import com.github.saphyra.apphub.lib.geometry.Coordinate;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.coordinate.ReferredCoordinate;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.coordinate.ReferredCoordinateFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.resource_delivery_request.ResourceDeliveryRequest;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.stored_resource.StoredResource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class RouteCalculator {
    private static final List<Coordinate> MOVEMENTS = List.of(
        new Coordinate(0, 1),
        new Coordinate(1, 0),
        new Coordinate(0, -1),
        new Coordinate(-1, 0)
    );

    private final MapWeighter mapWeighter;
    private final ReferredCoordinateFactory referredCoordinateFactory;
    private final CoordinateFinder coordinateFinder;

    public List<ReferredCoordinate> calculateAndSaveForResourceDeliveryRequestId(GameData gameData, UUID location, UUID referenceId, UUID resourceDeliveryRequestId) {
        ResourceDeliveryRequest request = gameData.getResourceDeliveryRequests()
            .findByIdValidated(resourceDeliveryRequestId);
        StoredResource storedResource = gameData.getStoredResources()
            .findByAllocatedByValidated(resourceDeliveryRequestId);

        Coordinate startPoint = coordinateFinder.getCoordinateByStoredResource(gameData, storedResource);
        Coordinate endPoint = coordinateFinder.getCoordinateByReservedStorageId(gameData, request.getReservedStorageId());

        return calculateAndSaveRoute(gameData, location, referenceId, startPoint, endPoint);
    }

    private List<ReferredCoordinate> calculateAndSaveRoute(GameData gameData, UUID location, UUID referenceId, Coordinate startPoint, Coordinate endPoint) {
        List<Coordinate> shortestRoute = calculateRoute(gameData, location, startPoint, endPoint);

        List<ReferredCoordinate> result = new ArrayList<>();
        for (int i = 0; i < shortestRoute.size(); i++) {
            result.add(referredCoordinateFactory.save(gameData, referenceId, shortestRoute.get(i), i));
        }

        return result;
    }

    private List<Coordinate> calculateRoute(GameData gameData, UUID location, Coordinate startPoint, Coordinate endPoint) {
        log.info("Calculating route from {} to {}", startPoint, endPoint);
        Map<Coordinate, Integer> map = mapWeighter.getWeightedMap(gameData, location);
        map.forEach((coordinate, weight) -> log.debug("Weight of coordinate {}: {}", coordinate, weight));
        if (startPoint == null || endPoint == null || !map.containsKey(startPoint) || !map.containsKey(endPoint)) {
            throw new IllegalArgumentException("Route endpoints must be present in the weighted map: " + startPoint + " -> " + endPoint);
        }
        map.forEach((coordinate, weight) -> {
            if (weight == null || weight < 0) {
                throw new IllegalArgumentException("Invalid route weight at " + coordinate + ": " + weight);
            }
        });

        Map<Coordinate, Long> distances = new HashMap<>();
        Map<Coordinate, Coordinate> predecessors = new HashMap<>();
        PriorityQueue<RouteStep> queue = new PriorityQueue<>(Comparator.comparingLong(RouteStep::weight));
        distances.put(startPoint, (long) map.get(startPoint));
        queue.offer(new RouteStep(startPoint, map.get(startPoint)));

        while (!queue.isEmpty()) {
            RouteStep current = queue.poll();
            if (current.weight() != distances.get(current.coordinate())) {
                continue;
            }
            if (current.coordinate().equals(endPoint)) {
                List<Coordinate> route = new ArrayList<>();
                for (Coordinate coordinate = endPoint; coordinate != null; coordinate = predecessors.get(coordinate)) {
                    route.add(coordinate);
                }
                Collections.reverse(route);
                log.info("Route calculated: {}", route);
                return route;
            }
            for (Coordinate movement : MOVEMENTS) {
                Coordinate neighbor = current.coordinate().add(movement);
                Integer weight = map.get(neighbor);
                if (weight == null) {
                    continue;
                }
                long distance = current.weight() + weight;
                if (distance < distances.getOrDefault(neighbor, Long.MAX_VALUE)) {
                    distances.put(neighbor, distance);
                    predecessors.put(neighbor, current.coordinate());
                    queue.offer(new RouteStep(neighbor, distance));
                }
            }
        }

        throw new IllegalStateException("No route found from " + startPoint + " to " + endPoint);
    }

    private record RouteStep(Coordinate coordinate, long weight) {
    }
}
