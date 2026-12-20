package com.restaurant.reservation.repository;

import com.restaurant.reservation.entity.MenuCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MenuCategoryRepository extends JpaRepository<MenuCategory, Long> {
    boolean existsByCategoryNameIgnoreCase(String categoryName);
    boolean existsByCategoryNameIgnoreCaseAndCategoryIdNot(String categoryName, Long categoryId);
    long countByActiveTrue();
    List<MenuCategory> findAllByOrderByCategoryNameAsc();
}
