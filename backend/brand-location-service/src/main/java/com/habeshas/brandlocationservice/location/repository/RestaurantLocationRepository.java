package com.habeshas.brandlocationservice.location.repository;

import com.habeshas.brandlocationservice.enums.LocationStatus;
import com.habeshas.brandlocationservice.location.entity.RestaurantLocationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RestaurantLocationRepository extends JpaRepository<RestaurantLocationEntity, UUID> {

    List<RestaurantLocationEntity> findByBrandId(UUID brandId);
    List<RestaurantLocationEntity> findByBrandIdAndStatus(UUID brandId, LocationStatus status);
    // Ensures a location actually belongs to the requested brand (good for multi-tenant security)
    Optional<RestaurantLocationEntity> findByIdAndBrandId(UUID id, UUID brandId);
}
