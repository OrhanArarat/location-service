package com.orhanararat.courier.tracking.location.mapper;

import com.orhanararat.courier.tracking.location.config.DefaultMapstructConfiguration;
import com.orhanararat.courier.tracking.location.constant.EventConstants;
import com.orhanararat.courier.tracking.location.dto.LocationRequest;
import com.orhanararat.courier.tracking.location.model.event.LocationEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = DefaultMapstructConfiguration.class)
public interface EventMapper {

    @Mapping(target = "eventType", constant = EventConstants.COURIER_LOCATION)
    @Mapping(target = "aggregateType", expression = "java(com.orhanararat.courier.tracking.location.enums.AggregateType.LOCATION.name())")
    @Mapping(target = "id", expression = "java(java.util.UUID.randomUUID())")
    @Mapping(target = "payloadId", source = "courierId")
    @Mapping(target = "lat", source = "request.lat")
    @Mapping(target = "lng", source = "request.lng")
    @Mapping(target = "time", source = "request.time")
    @Mapping(target = "previousLat", source = "prevLat")
    @Mapping(target = "previousLng", source = "prevLng")
    @Mapping(target = "distanceFromPrevious", source = "distanceDelta")
    @Mapping(target = "courierId", source = "courierId")
    LocationEvent convertUserEvent(LocationRequest request, Long courierId, Double prevLat, Double prevLng, Double distanceDelta);

}
