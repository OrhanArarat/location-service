package com.orhanararat.courier.tracking.location.dto.projection;

import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourierLocationProjectionDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 2477623246347606449L;

    private UUID id;

    private Long courierId;

    private Double lat;

    private Double lng;

    private Instant recordedAt;
}
