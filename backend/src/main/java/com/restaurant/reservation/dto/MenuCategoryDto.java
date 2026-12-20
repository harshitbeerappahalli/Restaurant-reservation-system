package com.restaurant.reservation.dto;

public record MenuCategoryDto(
        Long categoryId,
        String categoryName,
        String description,
        Boolean active,
        long itemCount
) {}
