package com.restaurant.reservation.dto;

import com.restaurant.reservation.entity.TableStatus;

public record TableAvailabilityDto(
        Long tableId,
        String tableNumber,
        Integer seatingCapacity,
        String sectionName,
        TableStatus tableStatus,
        boolean availableForSlot,
        String reason
) {}
