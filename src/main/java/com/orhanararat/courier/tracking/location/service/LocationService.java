package com.orhanararat.courier.tracking.location.service;

import com.orhanararat.courier.tracking.location.dto.LocationRequest;
import com.orhanararat.courier.tracking.location.dto.LocationResponse;
import com.orhanararat.courier.tracking.location.dto.response.CourierInfoResponseDto;
import com.orhanararat.courier.tracking.location.feign.CourierServiceClient;
import com.orhanararat.courier.tracking.location.kafka.LocationEventPublisher;
import com.orhanararat.courier.tracking.location.mapper.EventMapper;
import com.orhanararat.courier.tracking.location.mapper.LocationMapper;
import com.orhanararat.courier.tracking.location.model.CourierLocation;
import com.orhanararat.courier.tracking.location.model.event.LocationEvent;
import com.orhanararat.courier.tracking.location.repository.CourierLocationRepository;
import com.orhanararat.courier.tracking.location.util.DistanceCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocationService {

    private final CourierLocationRepository locationRepository;

    private final DistanceCalculator distanceCalculator;

    private final LocationEventPublisher eventPublisher;

    private final CourierServiceClient courierServiceClient;

    private final EventMapper eventMapper;
    private final LocationMapper locationMapper;

    @Transactional
    public LocationResponse processLocation(LocationRequest request) {
        log.info("Processing location for courierPhoneNumber={} lat={} lng={}",
                request.getPhoneNumber(), request.getLat(), request.getLng());

        var courierInfoByPhoneNumber = courierServiceClient.getCourierInfoByPhoneNumber(request.getPhoneNumber());

        CourierInfoResponseDto body = courierInfoByPhoneNumber.getBody();

        Pageable pageable = PageRequest.of(0, 1);
        var previous = locationRepository
                .findLatestByCourierId(body.getId(), pageable).stream().findFirst();

        Double prevLat = null, prevLng = null, distanceDelta = null;

        if (previous.isPresent()) {
            prevLat = previous.get().getLat();
            prevLng = previous.get().getLng();
            distanceDelta = distanceCalculator.calculate(
                    prevLat, prevLng, request.getLat(), request.getLng());
            log.debug("Distance from previous location: {} meters", distanceDelta);
        }

        CourierLocation saved = locationRepository.save(locationMapper.mapToEntity(request, body.getId()));

        LocationEvent event = eventMapper.convertUserEvent(request, body.getId(), prevLat, prevLng, distanceDelta);

        eventPublisher.publish(event);

        return locationMapper.mapToResponse(saved);
    }
}
