
package com.habeshas.brandlocationservice.brand;

import com.habeshas.brandlocationservice.brand.dtos.RestaurantBrandRequestDto;
import com.habeshas.brandlocationservice.brand.dtos.RestaurantBrandResponseDto;
import com.habeshas.brandlocationservice.brand.entity.RestaurantBrandEntity;
import com.habeshas.brandlocationservice.brand.mapper.RestaurantBrandMapper;
import com.habeshas.brandlocationservice.brand.repository.RestaurantBrandRepository;
import com.habeshas.brandlocationservice.brand.service.RestaurantBrandServiceImpl;
import com.habeshas.brandlocationservice.enums.BrandStatus;
import com.habeshas.brandlocationservice.exception.BrandNotFoundException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Restaurant Brand Service Unit Tests")
class RestaurantBrandServiceImpTest {

    @InjectMocks
    private RestaurantBrandServiceImpl brandService;

    @Mock
    private RestaurantBrandRepository brandRepository;

    @Mock
    private RestaurantBrandMapper brandMapper;

    private final UUID id = UUID.randomUUID();

    private RestaurantBrandEntity createBrand() {
        return RestaurantBrandEntity.create(
                "Ethiopian Cuisine",
                "This is East Africa dish"
        );
    }

    private RestaurantBrandResponseDto createBrandResponse() {
        LocalDateTime now = LocalDateTime.now();

        return new RestaurantBrandResponseDto(
                id,
                "Ethiopian Cuisine",
                "This is East Africa dish",
                BrandStatus.ACTIVE,
                now,
                now
        );
    }

    @Nested
    @DisplayName("Get Brand By ID Tests")
    class GetBrandByIdTest {

        @Test
        @DisplayName("Should return brand when brand exists")
        void shouldReturnBrandWhenBrandExists() {

            RestaurantBrandEntity brand = createBrand();
            RestaurantBrandResponseDto response = createBrandResponse();

            when(brandRepository.findById(id))
                    .thenReturn(Optional.of(brand));

            when(brandMapper.toResponseDto(brand))
                    .thenReturn(response);

            RestaurantBrandResponseDto result =
                    brandService.getBrandById(id);

            assertNotNull(result);
            assertEquals(response, result);

            verify(brandRepository).findById(id);
            verify(brandMapper).toResponseDto(brand);
        }

        @Test
        @DisplayName("Should throw exception when brand does not exist")
        void shouldThrowExceptionWhenBrandDoesNotExist() {

            when(brandRepository.findById(id))
                    .thenReturn(Optional.empty());

            assertThrows(
                    BrandNotFoundException.class,
                    () -> brandService.getBrandById(id)
            );

            verify(brandRepository).findById(id);
            verifyNoInteractions(brandMapper);
        }
    }

    @Nested
    @DisplayName("Update Brand Tests")
    class UpdateBrandTest {

        @Test
        @DisplayName("Should update brand when brand exists")
        void shouldUpdateBrandWhenBrandExists() {

            RestaurantBrandEntity brand = createBrand();

            RestaurantBrandRequestDto request =
                    new RestaurantBrandRequestDto(
                            "Updated Cuisine",
                            "Updated description"
                    );

            RestaurantBrandResponseDto response = createBrandResponse();

            when(brandRepository.findById(id))
                    .thenReturn(Optional.of(brand));

            when(brandMapper.toResponseDto(brand))
                    .thenReturn(response);

            RestaurantBrandResponseDto result =
                    brandService.updateBrand(id, request);

            assertNotNull(result);
            assertEquals(response, result);

            verify(brandRepository).findById(id);
            verify(brandMapper).updateBrand(request, brand);
            verify(brandRepository).save(brand);
            verify(brandMapper).toResponseDto(brand);
        }

        @Test
        @DisplayName("Should throw exception when brand does not exist")
        void shouldThrowExceptionWhenBrandDoesNotExist() {

            RestaurantBrandRequestDto request =
                    new RestaurantBrandRequestDto(
                            "Updated Cuisine",
                            "Updated description"
                    );

            when(brandRepository.findById(id))
                    .thenReturn(Optional.empty());

            assertThrows(
                    BrandNotFoundException.class,
                    () -> brandService.updateBrand(id, request)
            );

            verify(brandRepository).findById(id);
            verify(brandRepository, never()).save(any());
            verifyNoInteractions(brandMapper);
        }
    }

    @Nested
    @DisplayName("Get Restaurant Brand Tests")
    class GetRestaurantBrandTest {

        @Test
        @DisplayName("Should return first restaurant brand when brand exists")
        void shouldReturnRestaurantBrandWhenBrandExists() {

            RestaurantBrandEntity brand = createBrand();

            when(brandRepository.findFirstByOrderByCreatedAtAsc())
                    .thenReturn(Optional.of(brand));

            RestaurantBrandEntity result =
                    brandService.getRestaurantBrand();

            assertNotNull(result);
            assertEquals(brand, result);

            verify(brandRepository).findFirstByOrderByCreatedAtAsc();
            verifyNoInteractions(brandMapper);
        }

        @Test
        @DisplayName("Should throw exception when restaurant brand does not exist")
        void shouldThrowExceptionWhenBrandDoesNotExist() {

            when(brandRepository.findFirstByOrderByCreatedAtAsc())
                    .thenReturn(Optional.empty());

            assertThrows(
                    BrandNotFoundException.class,
                    () -> brandService.getRestaurantBrand()
            );

            verify(brandRepository).findFirstByOrderByCreatedAtAsc();
            verifyNoInteractions(brandMapper);
        }
    }
}
