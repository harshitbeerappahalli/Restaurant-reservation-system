package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.ReservationDto;
import com.restaurant.reservation.dto.ReservationRequest;
import com.restaurant.reservation.dto.TableAvailabilityDto;
import com.restaurant.reservation.entity.*;
import com.restaurant.reservation.exception.BusinessRuleException;
import com.restaurant.reservation.exception.ConflictException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.repository.CustomerRepository;
import com.restaurant.reservation.repository.DiningTableRepository;
import com.restaurant.reservation.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ReservationService {

    private static final List<ReservationStatus> ACTIVE_STATUSES = List.of(
            ReservationStatus.BOOKED, ReservationStatus.CHECKED_IN
    );

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final DiningTableRepository tableRepository;

    public ReservationService(
            ReservationRepository reservationRepository,
            CustomerRepository customerRepository,
            DiningTableRepository tableRepository
    ) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
    }

    @Transactional(readOnly = true)
    public List<ReservationDto> findAll(LocalDate date, ReservationStatus status, Long customerId, String search) {
        String query = search == null ? "" : search.trim().toLowerCase();
        List<Reservation> source = (date != null)
                ? reservationRepository.findByDateWithDetails(date)
                : (customerId != null
                    ? reservationRepository.findByCustomerIdWithDetails(customerId)
                    : reservationRepository.findAllWithDetails());

        return source.stream()
                .filter(r -> status == null || r.getStatus() == status)
                .filter(r -> customerId == null || r.getCustomer().getCustomerId().equals(customerId))
                .filter(r -> query.isEmpty()
                        || r.getReservationCode().toLowerCase().contains(query)
                        || r.getCustomer().getCustomerName().toLowerCase().contains(query)
                        || r.getCustomer().getPhone().toLowerCase().contains(query)
                        || r.getDiningTable().getTableNumber().toLowerCase().contains(query))
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReservationDto findById(Long id) {
        Reservation reservation = reservationRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));
        return toDto(reservation);
    }

    public ReservationDto create(ReservationRequest request) {
        validateTimeInterval(request.startTime(), request.endTime());

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + request.customerId()));

        DiningTable table = tableRepository.findById(request.tableId())
                .orElseThrow(() -> new ResourceNotFoundException("Dining table not found with ID: " + request.tableId()));

        ReservationStatus status = request.status() != null ? request.status() : ReservationStatus.BOOKED;

        validateTableAndCapacity(table, request.guestCount(), status);
        if (ACTIVE_STATUSES.contains(status)) {
            checkOverlappingReservations(table, request.reservationDate(), request.startTime(), request.endTime(), null);
        }

        String code = resolveReservationCode(request.reservationCode(), request.reservationDate(), null);

        Reservation reservation = new Reservation();
        reservation.setReservationCode(code);
        reservation.setCustomer(customer);
        reservation.setDiningTable(table);
        reservation.setReservationDate(request.reservationDate());
        reservation.setStartTime(request.startTime());
        reservation.setEndTime(request.endTime());
        reservation.setGuestCount(request.guestCount());
        reservation.setStatus(status);
        reservation.setSpecialRequest(trimToNull(request.specialRequest()));

        Reservation saved = reservationRepository.save(reservation);
        syncTableStatusIfToday(table, saved.getReservationDate());
        return toDto(saved);
    }

    public ReservationDto update(Long id, ReservationRequest request) {
        Reservation reservation = reservationRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));

        validateTimeInterval(request.startTime(), request.endTime());

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + request.customerId()));

        DiningTable previousTable = reservation.getDiningTable();
        DiningTable table = tableRepository.findById(request.tableId())
                .orElseThrow(() -> new ResourceNotFoundException("Dining table not found with ID: " + request.tableId()));

        ReservationStatus newStatus = request.status() != null ? request.status() : reservation.getStatus();

        validateTableAndCapacity(table, request.guestCount(), newStatus);
        if (ACTIVE_STATUSES.contains(newStatus)) {
            checkOverlappingReservations(table, request.reservationDate(), request.startTime(), request.endTime(), id);
        }

        String code = resolveReservationCode(request.reservationCode(), request.reservationDate(), id);

        reservation.setReservationCode(code);
        reservation.setCustomer(customer);
        reservation.setDiningTable(table);
        reservation.setReservationDate(request.reservationDate());
        reservation.setStartTime(request.startTime());
        reservation.setEndTime(request.endTime());
        reservation.setGuestCount(request.guestCount());
        reservation.setStatus(newStatus);
        reservation.setSpecialRequest(trimToNull(request.specialRequest()));

        Reservation saved = reservationRepository.save(reservation);
        syncTableStatusIfToday(previousTable, LocalDate.now());
        syncTableStatusIfToday(table, saved.getReservationDate());
        return toDto(saved);
    }

    public ReservationDto updateStatus(Long id, ReservationStatus newStatus) {
        Reservation reservation = reservationRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));

        if (ACTIVE_STATUSES.contains(newStatus) && !ACTIVE_STATUSES.contains(reservation.getStatus())) {
            validateTableAndCapacity(reservation.getDiningTable(), reservation.getGuestCount(), newStatus);
            checkOverlappingReservations(
                    reservation.getDiningTable(),
                    reservation.getReservationDate(),
                    reservation.getStartTime(),
                    reservation.getEndTime(),
                    id
            );
        }

        reservation.setStatus(newStatus);
        Reservation saved = reservationRepository.save(reservation);
        syncTableStatusIfToday(saved.getDiningTable(), saved.getReservationDate());
        return toDto(saved);
    }

    public void delete(Long id) {
        Reservation reservation = reservationRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));
        DiningTable table = reservation.getDiningTable();
        LocalDate date = reservation.getReservationDate();
        reservationRepository.delete(reservation);
        syncTableStatusIfToday(table, date);
    }

    @Transactional(readOnly = true)
    public List<TableAvailabilityDto> checkAvailability(
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            Integer guestCount,
            Long excludeReservationId
    ) {
        validateTimeInterval(startTime, endTime);
        int requestedGuests = (guestCount == null || guestCount < 1) ? 1 : guestCount;

        return tableRepository.findAllByOrderByTableNumberAsc().stream()
                .map(table -> {
                    if (table.getTableStatus() == TableStatus.OUT_OF_SERVICE) {
                        return new TableAvailabilityDto(
                                table.getTableId(), table.getTableNumber(), table.getSeatingCapacity(),
                                table.getSectionName(), table.getTableStatus(), false,
                                "Table is currently OUT_OF_SERVICE"
                        );
                    }
                    if (requestedGuests > table.getSeatingCapacity()) {
                        return new TableAvailabilityDto(
                                table.getTableId(), table.getTableNumber(), table.getSeatingCapacity(),
                                table.getSectionName(), table.getTableStatus(), false,
                                "Capacity (" + table.getSeatingCapacity() + ") is less than guest count (" + requestedGuests + ")"
                        );
                    }
                    List<Reservation> conflicts = reservationRepository.findOverlappingReservations(
                            table.getTableId(), date, startTime, endTime, ACTIVE_STATUSES, excludeReservationId);
                    if (!conflicts.isEmpty()) {
                        Reservation conflict = conflicts.getFirst();
                        return new TableAvailabilityDto(
                                table.getTableId(), table.getTableNumber(), table.getSeatingCapacity(),
                                table.getSectionName(), table.getTableStatus(), false,
                                "Overlaps with " + conflict.getReservationCode() + " ("
                                        + conflict.getStartTime() + " - " + conflict.getEndTime() + ")"
                        );
                    }
                    return new TableAvailabilityDto(
                            table.getTableId(), table.getTableNumber(), table.getSeatingCapacity(),
                            table.getSectionName(), table.getTableStatus(), true,
                            "Available for selected interval"
                    );
                })
                .toList();
    }

    private void validateTimeInterval(LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null) {
            throw new BusinessRuleException("Both start time and end time are required.");
        }
        if (!endTime.isAfter(startTime)) {
            throw new BusinessRuleException("End time (" + endTime + ") must be strictly after start time (" + startTime + ").");
        }
    }

    private void validateTableAndCapacity(DiningTable table, Integer guestCount, ReservationStatus status) {
        if (ACTIVE_STATUSES.contains(status) && table.getTableStatus() == TableStatus.OUT_OF_SERVICE) {
            throw new BusinessRuleException("Table " + table.getTableNumber() + " is OUT_OF_SERVICE and cannot be booked.");
        }
        if (guestCount > table.getSeatingCapacity()) {
            throw new BusinessRuleException(
                    "Guest count (" + guestCount + ") exceeds table " + table.getTableNumber()
                            + " seating capacity (" + table.getSeatingCapacity() + ").");
        }
    }

    private void checkOverlappingReservations(
            DiningTable table,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            Long excludeReservationId
    ) {
        List<Reservation> conflicts = reservationRepository.findOverlappingReservations(
                table.getTableId(), date, startTime, endTime, ACTIVE_STATUSES, excludeReservationId);
        if (!conflicts.isEmpty()) {
            Reservation existing = conflicts.getFirst();
            throw new ConflictException(
                    "Time-slot conflict: Table " + table.getTableNumber() + " is already booked on " + date
                            + " from " + existing.getStartTime() + " to " + existing.getEndTime()
                            + " (Reservation " + existing.getReservationCode() + ").");
        }
    }

    private String resolveReservationCode(String providedCode, LocalDate date, Long excludeId) {
        if (providedCode != null && !providedCode.trim().isEmpty()) {
            String code = providedCode.trim().toUpperCase();
            boolean exists = (excludeId == null)
                    ? reservationRepository.existsByReservationCodeIgnoreCase(code)
                    : reservationRepository.existsByReservationCodeIgnoreCaseAndReservationIdNot(code, excludeId);
            if (exists) {
                throw new ConflictException("Reservation code already exists: " + code);
            }
            return code;
        }
        String datePart = date.format(DateTimeFormatter.BASIC_ISO_DATE);
        String randomSuffix = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return "RES-" + datePart + "-" + randomSuffix;
    }

    private void syncTableStatusIfToday(DiningTable table, LocalDate reservationDate) {
        if (table.getTableStatus() == TableStatus.OUT_OF_SERVICE) {
            return;
        }
        LocalDate today = LocalDate.now();
        if (!today.equals(reservationDate)) {
            return;
        }
        List<Reservation> todaysForTable = reservationRepository.findByDateWithDetails(today).stream()
                .filter(r -> r.getDiningTable().getTableId().equals(table.getTableId()))
                .toList();

        boolean hasCheckedIn = todaysForTable.stream().anyMatch(r -> r.getStatus() == ReservationStatus.CHECKED_IN);
        boolean hasBooked = todaysForTable.stream().anyMatch(r -> r.getStatus() == ReservationStatus.BOOKED);

        if (hasCheckedIn) {
            table.setTableStatus(TableStatus.OCCUPIED);
        } else if (hasBooked) {
            table.setTableStatus(TableStatus.RESERVED);
        } else {
            table.setTableStatus(TableStatus.AVAILABLE);
        }
        tableRepository.save(table);
    }

    public ReservationDto toDto(Reservation r) {
        return new ReservationDto(
                r.getReservationId(),
                r.getReservationCode(),
                r.getCustomer().getCustomerId(),
                r.getCustomer().getCustomerName(),
                r.getCustomer().getPhone(),
                r.getDiningTable().getTableId(),
                r.getDiningTable().getTableNumber(),
                r.getDiningTable().getSectionName(),
                r.getDiningTable().getSeatingCapacity(),
                r.getReservationDate(),
                r.getStartTime(),
                r.getEndTime(),
                r.getGuestCount(),
                r.getStatus(),
                r.getSpecialRequest()
        );
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
