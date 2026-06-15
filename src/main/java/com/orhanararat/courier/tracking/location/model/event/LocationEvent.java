package com.orhanararat.courier.tracking.location.model.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class LocationEvent extends BaseEvent<UUID> {
    private Long courierId;
    private Double lat;
    private Double lng;
    private Instant time;
    private Double previousLat;
    private Double previousLng;
    private Double distanceFromPrevious;
}
