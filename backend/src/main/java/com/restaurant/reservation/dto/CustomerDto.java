package com.restaurant.reservation.dto;

public record CustomerDto(
        Long customerId,
        String customerName,
        String phone,
        String email,
        String notes,
        long totalReservations,
        long upcomingReservations
) {}
