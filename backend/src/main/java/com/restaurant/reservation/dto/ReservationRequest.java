package com.restaurant.reservation.dto;

import com.restaurant.reservation.entity.ReservationStatus;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;

public record ReservationRequest(
        @Size(max = 30, message = "Reservation code cannot exceed 30 characters")
        String reservationCode,

        @NotNull(message = "Customer is required")
        Long customerId,

        @NotNull(message = "Dining table is required")
        Long tableId,

        @NotNull(message = "Reservation date is required")
        LocalDate reservationDate,

        @NotNull(message = "Start time is required")
        LocalTime startTime,

        @NotNull(message = "End time is required")
        LocalTime endTime,

        @NotNull(message = "Guest count is required")
        @Min(value = 1, message = "Guest count must be at least 1")
        @Max(value = 30, message = "Guest count cannot exceed 30")
        Integer guestCount,

        ReservationStatus status,

        @Size(max = 500, message = "Special request cannot exceed 500 characters")
        String specialRequest
) {}
