package com.restaurant.reservation.repository;

import com.restaurant.reservation.entity.AvailabilityStatus;
import com.restaurant.reservation.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    boolean existsByItemCodeIgnoreCase(String itemCode);
    boolean existsByItemCodeIgnoreCaseAndMenuItemIdNot(String itemCode, Long menuItemId);
    long countByCategoryCategoryId(Long categoryId);
    long countByAvailabilityStatus(AvailabilityStatus availabilityStatus);

    @Query("SELECT m FROM MenuItem m JOIN FETCH m.category ORDER BY m.category.categoryName ASC, m.itemName ASC")
    List<MenuItem> findAllWithCategory();
}
