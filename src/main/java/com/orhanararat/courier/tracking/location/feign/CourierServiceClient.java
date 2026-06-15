package com.orhanararat.courier.tracking.location.feign;

import com.orhanararat.courier.tracking.location.dto.response.CourierInfoResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "courier-service-api", url = "http://localhost:8083")
public interface CourierServiceClient {

    @GetMapping("/api/v1/courier/{phoneNumber}")
    ResponseEntity<CourierInfoResponseDto> getCourierInfoByPhoneNumber(@PathVariable("phoneNumber") String phoneNumber);
}
