package com.orhanararat.courier.tracking.location.dto;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LocationResponse {
    private UUID id;
    private Long courierId;
    private Double lat;
    private Double lng;
    private Instant recordedAt;
}
