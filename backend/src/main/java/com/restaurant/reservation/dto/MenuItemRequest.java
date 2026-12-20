package com.restaurant.reservation.dto;

import com.restaurant.reservation.entity.AvailabilityStatus;
import com.restaurant.reservation.entity.DietaryLabel;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record MenuItemRequest(
        @NotBlank(message = "Item code is required")
        @Size(min = 2, max = 30, message = "Item code must be between 2 and 30 characters")
        @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "Item code can only contain letters, digits, hyphens, and underscores")
        String itemCode,

        @NotBlank(message = "Item name is required")
        @Size(min = 2, max = 120, message = "Item name must be between 2 and 120 characters")
        String itemName,

        @NotNull(message = "Menu category is required")
        Long categoryId,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than 0")
        @Digits(integer = 8, fraction = 2, message = "Price must have up to 8 digits and 2 decimal places")
        BigDecimal price,

        @NotNull(message = "Dietary label is required")
        DietaryLabel dietaryLabel,

        @NotNull(message = "Availability status is required")
        AvailabilityStatus availabilityStatus
) {}
