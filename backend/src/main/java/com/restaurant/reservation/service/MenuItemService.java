package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.MenuItemDto;
import com.restaurant.reservation.dto.MenuItemRequest;
import com.restaurant.reservation.entity.AvailabilityStatus;
import com.restaurant.reservation.entity.MenuCategory;
import com.restaurant.reservation.entity.MenuItem;
import com.restaurant.reservation.exception.ConflictException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.repository.MenuCategoryRepository;
import com.restaurant.reservation.repository.MenuItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final MenuCategoryRepository categoryRepository;

    public MenuItemService(MenuItemRepository menuItemRepository, MenuCategoryRepository categoryRepository) {
        this.menuItemRepository = menuItemRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<MenuItemDto> findAll(String search, Long categoryId, AvailabilityStatus availabilityStatus) {
        String query = search == null ? "" : search.trim().toLowerCase();
        return menuItemRepository.findAllWithCategory().stream()
                .filter(m -> categoryId == null || m.getCategory().getCategoryId().equals(categoryId))
                .filter(m -> availabilityStatus == null || m.getAvailabilityStatus() == availabilityStatus)
                .filter(m -> query.isEmpty()
                        || m.getItemName().toLowerCase().contains(query)
                        || m.getItemCode().toLowerCase().contains(query)
                        || m.getCategory().getCategoryName().toLowerCase().contains(query))
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public MenuItemDto findById(Long id) {
        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with ID: " + id));
        return toDto(item);
    }

    public MenuItemDto create(MenuItemRequest request) {
        String code = request.itemCode().trim().toUpperCase();
        if (menuItemRepository.existsByItemCodeIgnoreCase(code)) {
            throw new ConflictException("Menu item already exists with item code: " + code);
        }

        MenuCategory category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Menu category not found with ID: " + request.categoryId()));

        MenuItem item = new MenuItem();
        item.setItemCode(code);
        item.setItemName(request.itemName().trim());
        item.setCategory(category);
        item.setPrice(request.price());
        item.setDietaryLabel(request.dietaryLabel());
        item.setAvailabilityStatus(request.availabilityStatus());

        return toDto(menuItemRepository.save(item));
    }

    public MenuItemDto update(Long id, MenuItemRequest request) {
        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with ID: " + id));

        String code = request.itemCode().trim().toUpperCase();
        if (menuItemRepository.existsByItemCodeIgnoreCaseAndMenuItemIdNot(code, id)) {
            throw new ConflictException("Another menu item already uses item code: " + code);
        }

        MenuCategory category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Menu category not found with ID: " + request.categoryId()));

        item.setItemCode(code);
        item.setItemName(request.itemName().trim());
        item.setCategory(category);
        item.setPrice(request.price());
        item.setDietaryLabel(request.dietaryLabel());
        item.setAvailabilityStatus(request.availabilityStatus());

        return toDto(menuItemRepository.save(item));
    }

    public void delete(Long id) {
        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with ID: " + id));
        menuItemRepository.delete(item);
    }

    private MenuItemDto toDto(MenuItem item) {
        return new MenuItemDto(
                item.getMenuItemId(),
                item.getItemCode(),
                item.getItemName(),
                item.getCategory().getCategoryId(),
                item.getCategory().getCategoryName(),
                item.getPrice(),
                item.getDietaryLabel(),
                item.getAvailabilityStatus()
        );
    }
}
