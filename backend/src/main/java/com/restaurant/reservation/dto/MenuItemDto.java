package com.restaurant.reservation.dto;

import com.restaurant.reservation.entity.AvailabilityStatus;
import com.restaurant.reservation.entity.DietaryLabel;
import java.math.BigDecimal;

public record MenuItemDto(
        Long menuItemId,
        String itemCode,
        String itemName,
        Long categoryId,
        String categoryName,
        BigDecimal price,
        DietaryLabel dietaryLabel,
        AvailabilityStatus availabilityStatus
) {}
