package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.DiningTableDto;
import com.restaurant.reservation.dto.DiningTableRequest;
import com.restaurant.reservation.entity.DiningTable;
import com.restaurant.reservation.entity.ReservationStatus;
import com.restaurant.reservation.entity.TableStatus;
import com.restaurant.reservation.exception.ConflictException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.repository.DiningTableRepository;
import com.restaurant.reservation.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class DiningTableService {

    private static final List<ReservationStatus> ACTIVE_STATUSES = List.of(
            ReservationStatus.BOOKED, ReservationStatus.CHECKED_IN
    );

    private final DiningTableRepository tableRepository;
    private final ReservationRepository reservationRepository;

    public DiningTableService(DiningTableRepository tableRepository, ReservationRepository reservationRepository) {
        this.tableRepository = tableRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional(readOnly = true)
    public List<DiningTableDto> findAll(String search, String sectionName, TableStatus tableStatus) {
        String query = search == null ? "" : search.trim().toLowerCase();
        String section = sectionName == null ? "" : sectionName.trim().toLowerCase();
        return tableRepository.findAllByOrderByTableNumberAsc().stream()
                .filter(t -> tableStatus == null || t.getTableStatus() == tableStatus)
                .filter(t -> section.isEmpty() || t.getSectionName().toLowerCase().contains(section))
                .filter(t -> query.isEmpty()
                        || t.getTableNumber().toLowerCase().contains(query)
                        || t.getSectionName().toLowerCase().contains(query))
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public DiningTableDto findById(Long id) {
        DiningTable table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dining table not found with ID: " + id));
        return toDto(table);
    }

    public DiningTableDto create(DiningTableRequest request) {
        String number = request.tableNumber().trim().toUpperCase();
        if (tableRepository.existsByTableNumberIgnoreCase(number)) {
            throw new ConflictException("Dining table already exists with number: " + number);
        }

        DiningTable table = new DiningTable();
        table.setTableNumber(number);
        table.setSeatingCapacity(request.seatingCapacity());
        table.setSectionName(request.sectionName().trim());
        table.setTableStatus(request.tableStatus());

        return toDto(tableRepository.save(table));
    }

    public DiningTableDto update(Long id, DiningTableRequest request) {
        DiningTable table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dining table not found with ID: " + id));

        String number = request.tableNumber().trim().toUpperCase();
        if (tableRepository.existsByTableNumberIgnoreCaseAndTableIdNot(number, id)) {
            throw new ConflictException("Another dining table already uses number: " + number);
        }

        table.setTableNumber(number);
        table.setSeatingCapacity(request.seatingCapacity());
        table.setSectionName(request.sectionName().trim());
        table.setTableStatus(request.tableStatus());

        return toDto(tableRepository.save(table));
    }

    public void delete(Long id) {
        DiningTable table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dining table not found with ID: " + id));

        long upcomingCount = reservationRepository.countByDiningTableTableIdAndStatusInAndReservationDateGreaterThanEqual(
                id, ACTIVE_STATUSES, LocalDate.now());
        if (upcomingCount > 0) {
            throw new ConflictException(
                    "Cannot delete table " + table.getTableNumber() + " because it has " + upcomingCount
                            + " active/future reservation(s). Cancel or reassign them, or set table status to OUT_OF_SERVICE.");
        }

        long totalCount = reservationRepository.countByDiningTableTableId(id);
        if (totalCount > 0) {
            throw new ConflictException(
                    "Cannot delete table " + table.getTableNumber() + " because it is referenced by " + totalCount
                            + " historical reservation record(s). Set table status to OUT_OF_SERVICE instead.");
        }

        tableRepository.delete(table);
    }

    public DiningTableDto toDto(DiningTable table) {
        long activeCount = reservationRepository.countByDiningTableTableIdAndStatusInAndReservationDateGreaterThanEqual(
                table.getTableId(), ACTIVE_STATUSES, LocalDate.now());
        return new DiningTableDto(
                table.getTableId(),
                table.getTableNumber(),
                table.getSeatingCapacity(),
                table.getSectionName(),
                table.getTableStatus(),
                activeCount
        );
    }
}
