package com.habeshas.brandlocationservice.location.controller;

import com.habeshas.brandlocationservice.enums.LocationStatus;
import com.habeshas.brandlocationservice.location.dtos.RestaurantLocationRequestDto;
import com.habeshas.brandlocationservice.location.dtos.RestaurantLocationResponseDto;
import com.habeshas.brandlocationservice.location.service.RestaurantLocationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final RestaurantLocationService locationService;

    public LocationController(RestaurantLocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantLocationResponseDto> getLocationById(
            @PathVariable UUID id) {

        RestaurantLocationResponseDto locationResponse =
                locationService.getLocationById(id);

        return ResponseEntity.ok(locationResponse);
    }

    @GetMapping
    public ResponseEntity<List<RestaurantLocationResponseDto>> getAllLocations() {

        List<RestaurantLocationResponseDto> allLocations =
                locationService.getAllLocations();

        return ResponseEntity.ok(allLocations);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RestaurantLocationResponseDto> updateLocation(
            @PathVariable UUID id,
            @Valid @RequestBody RestaurantLocationRequestDto updateLocation) {

        RestaurantLocationResponseDto updatedResponse =
                locationService.updateLocation(id, updateLocation);

        return ResponseEntity.ok(updatedResponse);
    }

    @PostMapping
    public ResponseEntity<RestaurantLocationResponseDto> createLocation(
            @Valid @RequestBody RestaurantLocationRequestDto locationRequestDto) {

        RestaurantLocationResponseDto locationResponse =
                locationService.createLocation(locationRequestDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(locationResponse);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<RestaurantLocationResponseDto> updateLocationStatus(
            @PathVariable UUID id,
            @RequestParam LocationStatus locationStatus) {

        RestaurantLocationResponseDto responseDto =
                locationService.updateLocationStatus(id, locationStatus);

        return ResponseEntity.ok(responseDto);
    }
}