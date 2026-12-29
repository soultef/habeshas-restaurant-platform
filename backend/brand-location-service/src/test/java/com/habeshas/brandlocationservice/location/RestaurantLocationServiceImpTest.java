package com.habeshas.brandlocationservice.location;

import com.habeshas.brandlocationservice.brand.entity.RestaurantBrandEntity;
import com.habeshas.brandlocationservice.brand.service.RestaurantBrandService;
import com.habeshas.brandlocationservice.enums.LocationStatus;
import com.habeshas.brandlocationservice.exception.BrandNotFoundException;
import com.habeshas.brandlocationservice.exception.LocationNotFoundException;
import com.habeshas.brandlocationservice.location.dtos.RestaurantLocationRequestDto;
import com.habeshas.brandlocationservice.location.dtos.RestaurantLocationResponseDto;
import com.habeshas.brandlocationservice.location.entity.RestaurantLocationEntity;
import com.habeshas.brandlocationservice.location.mapper.RestaurantLocationMapper;
import com.habeshas.brandlocationservice.location.repository.RestaurantLocationRepository;
import com.habeshas.brandlocationservice.location.service.RestaurantLocationServiceImpl;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.data.jpa.domain.AbstractPersistable_.id;


@ExtendWith(MockitoExtension.class)
@DisplayName("Restaurant location service test")
public class RestaurantLocationServiceImpTest {


    @InjectMocks
    private RestaurantLocationServiceImpl locationService;

    @Mock
    private RestaurantLocationRepository locationRepository;

    @Mock
    private RestaurantBrandService brandService;

    @Mock
    private RestaurantLocationMapper locationMapper;

    private final UUID locationId = UUID.randomUUID();
    private final UUID brandId = UUID.randomUUID();

    private final RestaurantBrandEntity brand = RestaurantBrandEntity.create(
            "Habesha's restaurannt", "This is the discription");

    private final RestaurantLocationEntity locationEntity = new RestaurantLocationEntity(
            brand,
            "Habesha Downtown",
            "+1-555-019-2834",
            "downtown@habeshas.com",
            "123 Main St, Dallas, TX 75098",
            "America/Chicago",
            LocationStatus.COMING_SOON
    );


    private final RestaurantLocationEntity secondLocation = new RestaurantLocationEntity(
            brand,
            "Habesha Downtown",
            "+1-555-019-2834",
            "downtown@habeshas.com",
            "1000 Preston rd, plano, TX 75098",
            "America/Chicago",
            LocationStatus.ACTIVE
    );

    private final RestaurantLocationRequestDto requestDto = new RestaurantLocationRequestDto(
            "Habesha Downtown",
            "+1-555-019-2834",
            "downtown@habeshas.com",
            "123 Main St, Dallas, TX 75098",
            "America/Chicago",
            LocationStatus.COMING_SOON
    );

    private final RestaurantLocationResponseDto responseDto = new RestaurantLocationResponseDto(
            locationId,
            brandId,
            "Habesha Downtown",
            "+1-555-019-2834",
            "downtown@habeshas.com",
            "123 Main St, Dallas, TX 75098",
            "America/Chicago",
            LocalDateTime.now(),
            LocalDateTime.now(),
            LocationStatus.COMING_SOON
    );

    private final RestaurantLocationResponseDto secondResponse = new RestaurantLocationResponseDto(
            locationId,
            brandId,
            "Habesha Downtown",
            "+1-555-019-2834",
            "downtown@habeshas.com",
            "1000 Preston rd, plano, TX 75098",
            "America/Chicago",
            LocalDateTime.now(),
            LocalDateTime.now(),
            LocationStatus.ACTIVE
    );



    @Nested
     @DisplayName("Create location")
     class CreateLocationTest{

         @Test
         @DisplayName("Should create restaurant location successfully")
         void shouldCreateRestaurantLocationSuccessfully()
         {
             when(brandService.getRestaurantBrand()).thenReturn(brand);
             when(locationMapper.toEntity(requestDto, brand)).thenReturn(locationEntity);
             when(locationRepository.save(locationEntity)).thenReturn(locationEntity);
             when(locationMapper.toResponseDto(locationEntity)).thenReturn(responseDto);


             RestaurantLocationResponseDto actualResponseDto = locationService.createLocation(requestDto);

             assertNotNull(actualResponseDto);
             assertEquals(responseDto, actualResponseDto);

             verify(brandService).getRestaurantBrand();
             verify(locationRepository).save(locationEntity);

         }


         @Test
         @DisplayName("Should through exception when brand not found")
         void shouldThrowException_WhenBrandNotFound()
         {

             when(brandService.getRestaurantBrand()).thenThrow(new BrandNotFoundException());
             assertThrows(BrandNotFoundException.class, () -> locationService.createLocation(requestDto));

             verifyNoInteractions(locationMapper, locationRepository);
         }

     }


     @Nested
     @DisplayName("Get location by id")
    class GetLocationByIdTest{

         @Test
         @DisplayName("Should return location when id exists")
         void shouldReturnLocation_whenLocationFound()
         {
             when(locationRepository.findById(locationId)).thenReturn(Optional.of(locationEntity));
             when(locationMapper.toResponseDto(locationEntity)).thenReturn(responseDto);
             RestaurantLocationResponseDto locationResponse = locationService.getLocationById(locationId);

             assertNotNull(locationResponse);
             assertEquals(locationResponse, responseDto);

         }

         @Test
         @DisplayName("Should throws location not found exception when location not exits")
         void shouldThrowsLocationNotFoundException_whenLocationNotExits()
         {

             when(locationRepository.findById(locationId)).thenReturn(Optional.empty());
             assertThrows(LocationNotFoundException.class, () -> locationService.getLocationById(locationId));

             verify(locationRepository, times(1)).findById(locationId);
             verifyNoInteractions(locationMapper);
         }


     }


    @Nested
    @DisplayName("getAllLocations() tests")
    class GetAllLocationsTests {

        @Test
        @DisplayName("Should return all locations successfully")
        void shouldReturnAllLocations() {

            List<RestaurantLocationEntity> entities =
                    List.of(locationEntity, secondLocation);

            when(locationRepository.findAll())
                    .thenReturn(entities);

            when(locationMapper.toResponseDto(locationEntity))
                    .thenReturn(responseDto);

            when(locationMapper.toResponseDto(secondLocation))
                    .thenReturn(secondResponse);

            List<RestaurantLocationResponseDto> result =
                    locationService.getAllLocations();

            assertNotNull(result);
            assertEquals(2, result.size());
            assertSame(responseDto, result.get(0));
            assertSame(secondResponse, result.get(1));

            verify(locationRepository, times(1)).findAll();

            verify(locationMapper, times(1))
                    .toResponseDto(locationEntity);

            verify(locationMapper, times(1))
                    .toResponseDto(secondLocation);

            verifyNoMoreInteractions(locationRepository);
        }

        @Test
        @DisplayName("Should return empty list when no locations exist")
        void shouldReturnEmptyListWhenNoLocationsExist() {

            when(locationRepository.findAll())
                    .thenReturn(Collections.emptyList());

            List<RestaurantLocationResponseDto> result =
                    locationService.getAllLocations();

            assertNotNull(result);
            assertTrue(result.isEmpty());

            verify(locationRepository, times(1)).findAll();

            verifyNoInteractions(locationMapper);
            verifyNoMoreInteractions(locationRepository);
        }

        @Test
        @DisplayName("Should propagate exception when repository fails")
        void shouldThrowExceptionWhenRepositoryFails() {

            when(locationRepository.findAll())
                    .thenThrow(new RuntimeException("Database error"));

            RuntimeException exception = assertThrows(
                    RuntimeException.class,
                    () -> locationService.getAllLocations()
            );

            assertEquals("Database error", exception.getMessage());

            verify(locationRepository, times(1)).findAll();
            verifyNoInteractions(locationMapper);
        }
    }


    @Nested
    @DisplayName("updateLocation() tests")
    class UpdateLocationTests {

        @Test
        @DisplayName("Should update location successfully")
        void shouldUpdateLocationSuccessfully() {

            when(locationRepository.findById(locationId))
                    .thenReturn(Optional.of(locationEntity));

            doNothing().when(locationMapper)
                    .updateLocation(locationEntity, requestDto);

            when(locationMapper.toResponseDto(locationEntity))
                    .thenReturn(responseDto);

            RestaurantLocationResponseDto result =
                    locationService.updateLocation(locationId, requestDto);

            assertNotNull(result);
            assertSame(responseDto, result);

            verify(locationRepository, times(1))
                    .findById(locationId);

            verify(locationMapper, times(1))
                    .updateLocation(locationEntity, requestDto);

            verify(locationMapper, times(1))
                    .toResponseDto(locationEntity);

            verify(locationRepository, never())
                    .save(any(RestaurantLocationEntity.class));
        }

        @Test
        @DisplayName("Should throw exception when location does not exist")
        void shouldThrowExceptionWhenLocationDoesNotExist() {

            when(locationRepository.findById(locationId))
                    .thenReturn(Optional.empty());

            assertThrows(
                    LocationNotFoundException.class,
                    () -> locationService.updateLocation(
                            locationId,
                            requestDto
                    )
            );

            verify(locationRepository, times(1))
                    .findById(locationId);

            verifyNoInteractions(locationMapper);

            verify(locationRepository, never())
                    .save(any(RestaurantLocationEntity.class));
        }

        @Test
        @DisplayName("Should propagate exception when mapper fails")
        void shouldThrowExceptionWhenMapperFails() {

            when(locationRepository.findById(locationId))
                    .thenReturn(Optional.of(locationEntity));

            doThrow(new RuntimeException("Mapping error"))
                    .when(locationMapper)
                    .updateLocation(locationEntity, requestDto);

            RuntimeException exception = assertThrows(
                    RuntimeException.class,
                    () -> locationService.updateLocation(
                            locationId,
                            requestDto
                    )
            );

            assertEquals("Mapping error", exception.getMessage());

            verify(locationRepository).findById(locationId);

            verify(locationMapper)
                    .updateLocation(locationEntity, requestDto);

            verify(locationMapper, never())
                    .toResponseDto(any());
        }
    }


    @Nested
    @DisplayName("updateLocationStatus() tests")
    class UpdateLocationStatusTests {

        @Test
        @DisplayName("Should update location status successfully")
        void shouldUpdateLocationStatusSuccessfully() {

            LocationStatus newStatus = LocationStatus.ACTIVE;

            when(locationRepository.findById(locationId))
                    .thenReturn(Optional.of(locationEntity));

            when(locationRepository.save(locationEntity))
                    .thenReturn(locationEntity);

            when(locationMapper.toResponseDto(locationEntity))
                    .thenReturn(responseDto);

            RestaurantLocationResponseDto result =
                    locationService.updateLocationStatus(
                            locationId,
                            newStatus
                    );

            assertNotNull(result);
            assertSame(responseDto, result);
            assertEquals(newStatus, locationEntity.getStatus());

            verify(locationRepository).findById(locationId);

            verify(locationRepository).save(locationEntity);

            verify(locationMapper).toResponseDto(locationEntity);
        }

        @Test
        @DisplayName("Should throw exception when location does not exist")
        void shouldThrowExceptionWhenLocationDoesNotExist() {

            when(locationRepository.findById(locationId))
                    .thenReturn(Optional.empty());

            assertThrows(
                    LocationNotFoundException.class,
                    () -> locationService.updateLocationStatus(
                            locationId,
                            LocationStatus.ACTIVE
                    )
            );

            verify(locationRepository).findById(locationId);

            verify(locationRepository, never())
                    .save(any(RestaurantLocationEntity.class));

            verifyNoInteractions(locationMapper);
        }

        @Test
        @DisplayName("Should save the new status before mapping response")
        void shouldSaveStatusBeforeMappingResponse() {

            LocationStatus newStatus = LocationStatus.INACTIVE;

            when(locationRepository.findById(locationId))
                    .thenReturn(Optional.of(locationEntity));

            when(locationRepository.save(locationEntity))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            when(locationMapper.toResponseDto(locationEntity))
                    .thenReturn(responseDto);

            RestaurantLocationResponseDto result =
                    locationService.updateLocationStatus(
                            locationId,
                            newStatus
                    );

            assertEquals(newStatus, locationEntity.getStatus());
            assertSame(responseDto, result);

            InOrder inOrder = inOrder(
                    locationRepository,
                    locationMapper
            );

            inOrder.verify(locationRepository).findById(locationId);
            inOrder.verify(locationRepository).save(locationEntity);
            inOrder.verify(locationMapper)
                    .toResponseDto(locationEntity);
        }

        @Test
        @DisplayName("Should propagate exception when saving fails")
        void shouldThrowExceptionWhenSavingFails() {

            when(locationRepository.findById(locationId))
                    .thenReturn(Optional.of(locationEntity));

            when(locationRepository.save(locationEntity))
                    .thenThrow(new RuntimeException("Database save failed"));

            RuntimeException exception = assertThrows(
                    RuntimeException.class,
                    () -> locationService.updateLocationStatus(
                            locationId,
                            LocationStatus.ACTIVE
                    )
            );

            assertEquals(
                    "Database save failed",
                    exception.getMessage()
            );

            verify(locationRepository).findById(locationId);
            verify(locationRepository).save(locationEntity);

            verify(locationMapper, never())
                    .toResponseDto(any());
        }
    }
}
