package com.restaurant.reservation.repository;

import com.restaurant.reservation.entity.Reservation;
import com.restaurant.reservation.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByReservationCodeIgnoreCase(String reservationCode);
    boolean existsByReservationCodeIgnoreCaseAndReservationIdNot(String reservationCode, Long reservationId);

    long countByDiningTableTableId(Long tableId);
    long countByDiningTableTableIdAndStatusInAndReservationDateGreaterThanEqual(
            Long tableId, Collection<ReservationStatus> statuses, LocalDate fromDate);

    long countByCustomerCustomerId(Long customerId);
    long countByCustomerCustomerIdAndStatusInAndReservationDateGreaterThanEqual(
            Long customerId, Collection<ReservationStatus> statuses, LocalDate fromDate);

    long countByReservationDateAndStatus(LocalDate date, ReservationStatus status);
    long countByReservationDateGreaterThanEqualAndStatusIn(LocalDate fromDate, Collection<ReservationStatus> statuses);

    @Query("""
            SELECT r FROM Reservation r
            JOIN FETCH r.customer
            JOIN FETCH r.diningTable
            ORDER BY r.reservationDate DESC, r.startTime ASC
            """)
    List<Reservation> findAllWithDetails();

    @Query("""
            SELECT r FROM Reservation r
            JOIN FETCH r.customer
            JOIN FETCH r.diningTable
            WHERE r.reservationId = :id
            """)
    Optional<Reservation> findByIdWithDetails(@Param("id") Long id);

    @Query("""
            SELECT r FROM Reservation r
            JOIN FETCH r.customer
            JOIN FETCH r.diningTable
            WHERE r.reservationDate = :date
            ORDER BY r.startTime ASC
            """)
    List<Reservation> findByDateWithDetails(@Param("date") LocalDate date);

    @Query("""
            SELECT r FROM Reservation r
            JOIN FETCH r.customer
            JOIN FETCH r.diningTable
            WHERE r.customer.customerId = :customerId
            ORDER BY r.reservationDate DESC, r.startTime DESC
            """)
    List<Reservation> findByCustomerIdWithDetails(@Param("customerId") Long customerId);

    @Query("""
            SELECT r FROM Reservation r
            WHERE r.diningTable.tableId = :tableId
              AND r.reservationDate = :reservationDate
              AND r.status IN :activeStatuses
              AND r.startTime < :endTime
              AND r.endTime > :startTime
              AND (:excludeReservationId IS NULL OR r.reservationId <> :excludeReservationId)
            """)
    List<Reservation> findOverlappingReservations(
            @Param("tableId") Long tableId,
            @Param("reservationDate") LocalDate reservationDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("activeStatuses") Collection<ReservationStatus> activeStatuses,
            @Param("excludeReservationId") Long excludeReservationId
    );
}
