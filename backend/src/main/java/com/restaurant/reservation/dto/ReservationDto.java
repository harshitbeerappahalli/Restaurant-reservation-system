package com.restaurant.reservation.dto;

import com.restaurant.reservation.entity.ReservationStatus;
import java.time.LocalDate;
import java.time.LocalTime;

public record ReservationDto(
        Long reservationId,
        String reservationCode,
        Long customerId,
        String customerName,
        String customerPhone,
        Long tableId,
        String tableNumber,
        String sectionName,
        Integer tableCapacity,
        LocalDate reservationDate,
        LocalTime startTime,
        LocalTime endTime,
        Integer guestCount,
        ReservationStatus status,
        String specialRequest
) {}
