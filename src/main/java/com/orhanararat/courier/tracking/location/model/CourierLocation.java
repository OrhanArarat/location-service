package com.orhanararat.courier.tracking.location.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.UUID;

@Document(collection = "courier_location")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class CourierLocation extends BaseEntity<UUID> {

    @Id
    private UUID id;

    private Long courierId;

    private Double lat;

    private Double lng;

    private Instant recordedAt;

}
