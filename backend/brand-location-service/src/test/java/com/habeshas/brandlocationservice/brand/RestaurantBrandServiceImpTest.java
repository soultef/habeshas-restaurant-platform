package com.habeshas.brandlocationservice.brand;

import com.habeshas.brandlocationservice.brand.dtos.RestaurantBrandResponseDto;
import com.habeshas.brandlocationservice.brand.entity.RestaurantBrandEntity;
import com.habeshas.brandlocationservice.brand.mapper.RestaurantBrandMapper;
import com.habeshas.brandlocationservice.brand.repository.RestaurantBrandRepository;
import com.habeshas.brandlocationservice.enums.BrandStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class RestaurantBrandServiceImpTest {

   @Mock
    RestaurantBrandRepository brandRepository;

   @Mock
    RestaurantBrandMapper brandMapper;

   UUID id = UUID.randomUUID();

    @Nested
    @DisplayName("Get Brand By Id Tests")
    class GetBrandByIDTest
    {
        @Test
        void getBrandById_shouldReturnBrand_whenBrandExists()
        {
            RestaurantBrandEntity brandEntity = RestaurantBrandEntity.create();
            RestaurantBrandResponseDto responseDto = new RestaurantBrandResponseDto(
                    id,
                    "Ethiopian Cuisine",
                    "This is east african dish",
                    BrandStatus.ACTIVE,
                    LocalDateTime.now(),
                    LocalDateTime.now()

            );

        }


        @Test
        void getBrandById_shouldThrow_brandNotFoundException_whenBrandDoesNotExist()
        {

        }

    }


    @Nested
    @DisplayName("Update Brand Tests")
    class UpdateBrandTest
    {
        @Test
        void updateBrand_shouldUpdateBrand_whenBrandExists()
        {

        }

        @Test
        void updateBrand_shouldThrow_brandNotFoundException_whenBrandDoesNotExist()
        {

        }
    }


    @Nested
    @DisplayName("Get Restaurant Brand Tests")
    class GetRestaurantBrandTest
    {
        @Test
        void shouldReturnBrand_whenBrandExists()
        {

        }

        @Test
        void shouldThrowBrandNotFoundException_whenBrandDoesNotExist()
        {

        }

    }
}
