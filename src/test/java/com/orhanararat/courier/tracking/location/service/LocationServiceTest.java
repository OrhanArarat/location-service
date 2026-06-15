package com.orhanararat.courier.tracking.location.service;

import com.orhanararat.courier.tracking.location.dto.LocationRequest;
import com.orhanararat.courier.tracking.location.dto.LocationResponse;
import com.orhanararat.courier.tracking.location.dto.projection.CourierLocationProjectionDto;
import com.orhanararat.courier.tracking.location.dto.response.CourierInfoResponseDto;
import com.orhanararat.courier.tracking.location.feign.CourierServiceClient;
import com.orhanararat.courier.tracking.location.kafka.LocationEventPublisher;
import com.orhanararat.courier.tracking.location.mapper.EventMapper;
import com.orhanararat.courier.tracking.location.mapper.LocationMapper;
import com.orhanararat.courier.tracking.location.model.CourierLocation;
import com.orhanararat.courier.tracking.location.model.event.LocationEvent;
import com.orhanararat.courier.tracking.location.repository.CourierLocationRepository;
import com.orhanararat.courier.tracking.location.util.DistanceCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocationServiceTest {

    @Mock
    private CourierLocationRepository locationRepository;

    @Mock
    private DistanceCalculator distanceCalculator;

    @Mock
    private LocationEventPublisher eventPublisher;

    @Mock
    private CourierServiceClient courierServiceClient;

    @Mock
    private EventMapper eventMapper;

    @Mock
    private LocationMapper locationMapper;

    @InjectMocks
    private LocationService service;

    private LocationRequest request;
    private CourierInfoResponseDto courierInfo;
    private ResponseEntity<CourierInfoResponseDto> courierResponse;

    @BeforeEach
    void setUp() {
        request = LocationRequest.builder()
                .phoneNumber("05551234567")
                .lat(41.0060)
                .lng(28.9760)
                .build();

        courierInfo = CourierInfoResponseDto.builder()
                .id(42L)
                .build();

        courierResponse = ResponseEntity.ok(courierInfo);
    }


    @Test
    void processLocation_noPreviousLocation_publishesEventWithNullDelta() {
        when(courierServiceClient.getCourierInfoByPhoneNumber(request.getPhoneNumber()))
                .thenReturn(courierResponse);
        when(locationRepository.findLatestByCourierId(eq(42L), any(Pageable.class)))
                .thenReturn(Page.empty());

        CourierLocation savedEntity = new CourierLocation();
        LocationResponse expectedResponse = new LocationResponse();
        LocationEvent event = new LocationEvent();

        when(locationMapper.mapToEntity(request, 42L)).thenReturn(savedEntity);
        when(locationRepository.save(savedEntity)).thenReturn(savedEntity);
        when(eventMapper.convertUserEvent(request, 42L, null, null, null)).thenReturn(event);
        when(locationMapper.mapToResponse(savedEntity)).thenReturn(expectedResponse);

        LocationResponse result = service.processLocation(request);

        assertThat(result).isEqualTo(expectedResponse);
        verify(distanceCalculator, never()).calculate(anyDouble(), anyDouble(), anyDouble(), anyDouble());
        verify(eventPublisher).publish(event);
    }

    @Test
    void processLocation_withPreviousLocation_calculatesDistanceAndPublishes() {
        CourierLocationProjectionDto previous = CourierLocationProjectionDto.builder()
                .lat(41.0050)
                .lng(28.9750)
                .build();

        Page<CourierLocationProjectionDto> page = new PageImpl<CourierLocationProjectionDto>(
                List.of(previous),
                PageRequest.of(0, 1),
                0
        );

        when(courierServiceClient.getCourierInfoByPhoneNumber(request.getPhoneNumber()))
                .thenReturn(courierResponse);
        when(locationRepository.findLatestByCourierId(eq(42L), any(Pageable.class)))
                .thenReturn(page);
        when(distanceCalculator.calculate(41.0050, 28.9750, request.getLat(), request.getLng()))
                .thenReturn(120.5);

        CourierLocation savedEntity = new CourierLocation();
        LocationResponse expectedResponse = new LocationResponse();
        LocationEvent event = new LocationEvent();

        when(locationMapper.mapToEntity(request, 42L)).thenReturn(savedEntity);
        when(locationRepository.save(savedEntity)).thenReturn(savedEntity);
        when(eventMapper.convertUserEvent(request, 42L, 41.0050, 28.9750, 120.5)).thenReturn(event);
        when(locationMapper.mapToResponse(savedEntity)).thenReturn(expectedResponse);

        LocationResponse result = service.processLocation(request);

        assertThat(result).isEqualTo(expectedResponse);
        verify(distanceCalculator).calculate(41.0050, 28.9750, request.getLat(), request.getLng());
        verify(eventPublisher).publish(event);
    }

    @Test
    void processLocation_savedEntityIsMappedToResponse() {
        when(courierServiceClient.getCourierInfoByPhoneNumber(request.getPhoneNumber()))
                .thenReturn(courierResponse);
        when(locationRepository.findLatestByCourierId(eq(42L), any(Pageable.class)))
                .thenReturn(Page.empty());

        var id = UUID.randomUUID();
        CourierLocation savedEntity = CourierLocation.builder().id(id).build();
        LocationResponse expectedResponse = LocationResponse.builder().id(id).build();
        LocationEvent event = new LocationEvent();

        when(locationMapper.mapToEntity(request, 42L)).thenReturn(savedEntity);
        when(locationRepository.save(savedEntity)).thenReturn(savedEntity);
        when(eventMapper.convertUserEvent(any(), anyLong(), any(), any(), any())).thenReturn(event);
        when(locationMapper.mapToResponse(savedEntity)).thenReturn(expectedResponse);

        LocationResponse result = service.processLocation(request);

        assertThat(result.getId()).isEqualTo(id);
    }

    @Test
    void processLocation_courierClientThrows_propagatesException() {
        when(courierServiceClient.getCourierInfoByPhoneNumber(request.getPhoneNumber()))
                .thenThrow(new RuntimeException("Feign error"));

        assertThatThrownBy(() -> service.processLocation(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Feign error");

        verifyNoInteractions(locationRepository, eventPublisher);
    }

    @Test
    void processLocation_eventIsPublishedExactlyOnce() {
        when(courierServiceClient.getCourierInfoByPhoneNumber(request.getPhoneNumber()))
                .thenReturn(courierResponse);
        when(locationRepository.findLatestByCourierId(eq(42L), any(Pageable.class)))
                .thenReturn(Page.empty());

        CourierLocation entity = new CourierLocation();
        LocationEvent event = new LocationEvent();

        when(locationMapper.mapToEntity(any(), anyLong())).thenReturn(entity);
        when(locationRepository.save(entity)).thenReturn(entity);
        when(eventMapper.convertUserEvent(any(), anyLong(), any(), any(), any())).thenReturn(event);
        when(locationMapper.mapToResponse(entity)).thenReturn(new LocationResponse());

        service.processLocation(request);

        verify(eventPublisher, times(1)).publish(event);
    }

    @Test
    void processLocation_saveHappensBeforePublish() {
        when(courierServiceClient.getCourierInfoByPhoneNumber(request.getPhoneNumber()))
                .thenReturn(courierResponse);
        when(locationRepository.findLatestByCourierId(eq(42L), any(Pageable.class)))
                .thenReturn(Page.empty());

        CourierLocation entity = new CourierLocation();
        LocationEvent event = new LocationEvent();

        when(locationMapper.mapToEntity(any(), anyLong())).thenReturn(entity);
        when(locationRepository.save(entity)).thenReturn(entity);
        when(eventMapper.convertUserEvent(any(), anyLong(), any(), any(), any())).thenReturn(event);
        when(locationMapper.mapToResponse(entity)).thenReturn(new LocationResponse());

        InOrder inOrder = inOrder(locationRepository, eventPublisher);

        service.processLocation(request);

        inOrder.verify(locationRepository).save(entity);
        inOrder.verify(eventPublisher).publish(event);
    }
}
