package com.restaurant.reservation;

import com.restaurant.reservation.dto.ReservationRequest;
import com.restaurant.reservation.entity.*;
import com.restaurant.reservation.exception.BusinessRuleException;
import com.restaurant.reservation.exception.ConflictException;
import com.restaurant.reservation.repository.CustomerRepository;
import com.restaurant.reservation.repository.DiningTableRepository;
import com.restaurant.reservation.repository.ReservationRepository;
import com.restaurant.reservation.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private DiningTableRepository tableRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Customer sampleCustomer;
    private DiningTable sampleTable;

    @BeforeEach
    void setUp() {
        sampleCustomer = new Customer();
        sampleCustomer.setCustomerId(1L);
        sampleCustomer.setCustomerName("Aarav Sharma");
        sampleCustomer.setPhone("9876543210");

        sampleTable = new DiningTable();
        sampleTable.setTableId(1L);
        sampleTable.setTableNumber("T01");
        sampleTable.setSeatingCapacity(4);
        sampleTable.setSectionName("Main Hall");
        sampleTable.setTableStatus(TableStatus.AVAILABLE);
    }

    @Test
    void shouldRejectWhenGuestCountExceedsTableCapacity() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(sampleCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(sampleTable));

        ReservationRequest request = new ReservationRequest(
                "RES-TEST-01", 1L, 1L,
                LocalDate.now().plusDays(1),
                LocalTime.of(19, 0),
                LocalTime.of(20, 30),
                6,
                ReservationStatus.BOOKED,
                null
        );

        assertThrows(BusinessRuleException.class, () -> reservationService.create(request));
    }

    @Test
    void shouldRejectWhenTimeSlotOverlapsExistingBooking() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(sampleCustomer));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(sampleTable));

        Reservation existing = new Reservation();
        existing.setReservationCode("RES-EXISTING-01");
        existing.setStartTime(LocalTime.of(19, 0));
        existing.setEndTime(LocalTime.of(21, 0));

        when(reservationRepository.findOverlappingReservations(
                eq(1L), any(), any(), any(), anyCollection(), isNull()))
                .thenReturn(List.of(existing));

        ReservationRequest request = new ReservationRequest(
                "RES-TEST-02", 1L, 1L,
                LocalDate.now().plusDays(1),
                LocalTime.of(19, 30),
                LocalTime.of(20, 30),
                2,
                ReservationStatus.BOOKED,
                null
        );

        assertThrows(ConflictException.class, () -> reservationService.create(request));
    }

    @Test
    void shouldRejectWhenEndTimeIsNotAfterStartTime() {
        ReservationRequest request = new ReservationRequest(
                "RES-TEST-03", 1L, 1L,
                LocalDate.now().plusDays(1),
                LocalTime.of(20, 0),
                LocalTime.of(19, 0),
                2,
                ReservationStatus.BOOKED,
                null
        );

        assertThrows(BusinessRuleException.class, () -> reservationService.create(request));
    }
}
