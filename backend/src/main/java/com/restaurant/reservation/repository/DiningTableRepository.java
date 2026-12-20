package com.restaurant.reservation.repository;

import com.restaurant.reservation.entity.DiningTable;
import com.restaurant.reservation.entity.TableStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiningTableRepository extends JpaRepository<DiningTable, Long> {
    boolean existsByTableNumberIgnoreCase(String tableNumber);
    boolean existsByTableNumberIgnoreCaseAndTableIdNot(String tableNumber, Long tableId);
    long countByTableStatus(TableStatus tableStatus);
    List<DiningTable> findAllByOrderByTableNumberAsc();
}
