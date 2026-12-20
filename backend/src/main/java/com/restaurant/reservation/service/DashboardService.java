package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.DashboardSummaryDto;
import com.restaurant.reservation.dto.DiningTableDto;
import com.restaurant.reservation.dto.ReservationDto;
import com.restaurant.reservation.entity.AvailabilityStatus;
import com.restaurant.reservation.entity.ReservationStatus;
import com.restaurant.reservation.entity.TableStatus;
import com.restaurant.reservation.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final MenuCategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final DiningTableRepository tableRepository;
    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;
    private final DiningTableService diningTableService;
    private final ReservationService reservationService;

    public DashboardService(
            MenuCategoryRepository categoryRepository,
            MenuItemRepository menuItemRepository,
            DiningTableRepository tableRepository,
            CustomerRepository customerRepository,
            ReservationRepository reservationRepository,
            DiningTableService diningTableService,
            ReservationService reservationService
    ) {
        this.categoryRepository = categoryRepository;
        this.menuItemRepository = menuItemRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
        this.reservationRepository = reservationRepository;
        this.diningTableService = diningTableService;
        this.reservationService = reservationService;
    }

    public DashboardSummaryDto getSummary() {
        LocalDate today = LocalDate.now();
        List<ReservationDto> todayReservations = reservationRepository.findByDateWithDetails(today)
                .stream()
                .map(reservationService::toDto)
                .toList();

        List<DiningTableDto> tables = tableRepository.findAllByOrderByTableNumberAsc()
                .stream()
                .map(diningTableService::toDto)
                .toList();

        return new DashboardSummaryDto(
                today,
                categoryRepository.count(),
                categoryRepository.countByActiveTrue(),
                menuItemRepository.count(),
                menuItemRepository.countByAvailabilityStatus(AvailabilityStatus.AVAILABLE),
                tableRepository.count(),
                tableRepository.countByTableStatus(TableStatus.AVAILABLE),
                tableRepository.countByTableStatus(TableStatus.OCCUPIED),
                tableRepository.countByTableStatus(TableStatus.RESERVED),
                tableRepository.countByTableStatus(TableStatus.OUT_OF_SERVICE),
                customerRepository.count(),
                todayReservations.size(),
                reservationRepository.countByReservationDateAndStatus(today, ReservationStatus.BOOKED),
                reservationRepository.countByReservationDateAndStatus(today, ReservationStatus.CHECKED_IN),
                reservationRepository.countByReservationDateAndStatus(today, ReservationStatus.COMPLETED),
                reservationRepository.countByReservationDateAndStatus(today, ReservationStatus.CANCELLED),
                reservationRepository.countByReservationDateGreaterThanEqualAndStatusIn(
                        today, List.of(ReservationStatus.BOOKED, ReservationStatus.CHECKED_IN)),
                tables,
                todayReservations
        );
    }
}
