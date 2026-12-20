package com.restaurant.reservation.dto;

import com.restaurant.reservation.entity.TableStatus;

public record DiningTableDto(
        Long tableId,
        String tableNumber,
        Integer seatingCapacity,
        String sectionName,
        TableStatus tableStatus,
        long activeReservationCount
) {}
