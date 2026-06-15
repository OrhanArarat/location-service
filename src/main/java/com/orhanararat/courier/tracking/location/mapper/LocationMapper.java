package com.orhanararat.courier.tracking.location.mapper;

import com.orhanararat.courier.tracking.location.config.DefaultMapstructConfiguration;
import com.orhanararat.courier.tracking.location.dto.LocationRequest;
import com.orhanararat.courier.tracking.location.dto.LocationResponse;
import com.orhanararat.courier.tracking.location.model.CourierLocation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = DefaultMapstructConfiguration.class)
public interface LocationMapper {

    @Mapping(target = "id", expression = "java(java.util.UUID.randomUUID())")
    @Mapping(target = "courierId", source = "courierId")
    @Mapping(target = "lat", source = "request.lat")
    @Mapping(target = "lng", source = "request.lng")
    @Mapping(target = "recordedAt", source = "request.time")
    CourierLocation mapToEntity(LocationRequest request, Long courierId);

    @Mapping(target = "id", source = "courierLocation.id")
    @Mapping(target = "courierId", source = "courierLocation.courierId")
    @Mapping(target = "lat", source = "courierLocation.lat")
    @Mapping(target = "lng", source = "courierLocation.lng")
    @Mapping(target = "recordedAt", source = "courierLocation.recordedAt")
    LocationResponse mapToResponse(CourierLocation courierLocation);

}
