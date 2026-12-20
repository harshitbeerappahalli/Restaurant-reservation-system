package com.restaurant.reservation.dto;

import java.time.LocalDate;
import java.util.List;

public record DashboardSummaryDto(
        LocalDate today,
        long totalCategories,
        long activeCategories,
        long totalMenuItems,
        long availableMenuItems,
        long totalTables,
        long availableTables,
        long occupiedTables,
        long reservedTables,
        long outOfServiceTables,
        long totalCustomers,
        long todayReservationsCount,
        long todayBookedCount,
        long todayCheckedInCount,
        long todayCompletedCount,
        long todayCancelledCount,
        long upcomingReservationsCount,
        List<DiningTableDto> tables,
        List<ReservationDto> todayReservations
) {}
