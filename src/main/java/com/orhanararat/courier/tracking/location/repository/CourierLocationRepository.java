package com.orhanararat.courier.tracking.location.repository;

import com.orhanararat.courier.tracking.location.dto.projection.CourierLocationProjectionDto;
import com.orhanararat.courier.tracking.location.model.CourierLocation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CourierLocationRepository extends MongoRepository<CourierLocation, Long> {

    @Query(value = "{'courierId': ?0, 'deleted': false}",
            fields = "{'_id': 1, 'courierId': 1, 'lat': 1, lng: 1, recordedAt: 1}",
            sort = "{ 'recordedAt': -1 }")
    Page<CourierLocationProjectionDto> findLatestByCourierId(Long courierId, Pageable pageable);
}
