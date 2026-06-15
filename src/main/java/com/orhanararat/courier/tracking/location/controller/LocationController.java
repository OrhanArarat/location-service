package com.orhanararat.courier.tracking.location.controller;

import com.orhanararat.courier.tracking.location.dto.LocationRequest;
import com.orhanararat.courier.tracking.location.dto.LocationResponse;
import com.orhanararat.courier.tracking.location.service.LocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/locations")
@RequiredArgsConstructor
@Slf4j
public class LocationController {

    private final LocationService locationService;

    @PostMapping
    public ResponseEntity<LocationResponse> recordLocation(
            @Valid @RequestBody LocationRequest request) {
        LocationResponse response = locationService.processLocation(request);
        return ResponseEntity.ok(response);
    }
}
