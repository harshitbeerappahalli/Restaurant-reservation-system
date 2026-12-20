package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.MenuCategoryDto;
import com.restaurant.reservation.dto.MenuCategoryRequest;
import com.restaurant.reservation.entity.MenuCategory;
import com.restaurant.reservation.exception.ConflictException;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.repository.MenuCategoryRepository;
import com.restaurant.reservation.repository.MenuItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MenuCategoryService {

    private final MenuCategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;

    public MenuCategoryService(MenuCategoryRepository categoryRepository, MenuItemRepository menuItemRepository) {
        this.categoryRepository = categoryRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Transactional(readOnly = true)
    public List<MenuCategoryDto> findAll(String search, Boolean active) {
        String query = search == null ? "" : search.trim().toLowerCase();
        return categoryRepository.findAllByOrderByCategoryNameAsc().stream()
                .filter(c -> active == null || active.equals(c.getActive()))
                .filter(c -> query.isEmpty()
                        || c.getCategoryName().toLowerCase().contains(query)
                        || (c.getDescription() != null && c.getDescription().toLowerCase().contains(query)))
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public MenuCategoryDto findById(Long id) {
        MenuCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu category not found with ID: " + id));
        return toDto(category);
    }

    public MenuCategoryDto create(MenuCategoryRequest request) {
        String name = request.categoryName().trim();
        if (categoryRepository.existsByCategoryNameIgnoreCase(name)) {
            throw new ConflictException("Menu category already exists with name: " + name);
        }

        MenuCategory category = new MenuCategory();
        category.setCategoryName(name);
        category.setDescription(trimToNull(request.description()));
        category.setActive(request.active());

        return toDto(categoryRepository.save(category));
    }

    public MenuCategoryDto update(Long id, MenuCategoryRequest request) {
        MenuCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu category not found with ID: " + id));

        String name = request.categoryName().trim();
        if (categoryRepository.existsByCategoryNameIgnoreCaseAndCategoryIdNot(name, id)) {
            throw new ConflictException("Another menu category already uses the name: " + name);
        }

        category.setCategoryName(name);
        category.setDescription(trimToNull(request.description()));
        category.setActive(request.active());

        return toDto(categoryRepository.save(category));
    }

    public MenuCategoryDto toggleActive(Long id) {
        MenuCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu category not found with ID: " + id));
        category.setActive(!Boolean.TRUE.equals(category.getActive()));
        return toDto(categoryRepository.save(category));
    }

    public void delete(Long id) {
        MenuCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu category not found with ID: " + id));

        long itemCount = menuItemRepository.countByCategoryCategoryId(id);
        if (itemCount > 0) {
            throw new ConflictException(
                    "Cannot delete category '" + category.getCategoryName() + "' because it has "
                            + itemCount + " menu item(s). Deactivate the category or reassign/delete its items first.");
        }

        categoryRepository.delete(category);
    }

    private MenuCategoryDto toDto(MenuCategory category) {
        long count = menuItemRepository.countByCategoryCategoryId(category.getCategoryId());
        return new MenuCategoryDto(
                category.getCategoryId(),
                category.getCategoryName(),
                category.getDescription(),
                category.getActive(),
                count
        );
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
