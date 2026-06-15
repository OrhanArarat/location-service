package com.orhanararat.courier.tracking.location.model.event;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;


@JsonSubTypes({
        @JsonSubTypes.Type(value = LocationEvent.class)
})
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonTypeInfo(use = JsonTypeInfo.Id.NONE, property = "eventType")
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public abstract class BaseEvent<T> {

    private T id;

    private String eventType;

    private String aggregateType;

    @JsonIgnore
    private String payloadId;


    @JsonIgnore
    private String topic;

    @JsonIgnore
    private String correlationId;
}
