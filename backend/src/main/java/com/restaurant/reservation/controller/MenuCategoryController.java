package com.restaurant.reservation.controller;

import com.restaurant.reservation.dto.MenuCategoryDto;
import com.restaurant.reservation.dto.MenuCategoryRequest;
import com.restaurant.reservation.service.MenuCategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu-categories")
public class MenuCategoryController {

    private final MenuCategoryService categoryService;

    public MenuCategoryController(MenuCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<MenuCategoryDto> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active
    ) {
        return categoryService.findAll(search, active);
    }

    @GetMapping("/{id}")
    public MenuCategoryDto getById(@PathVariable Long id) {
        return categoryService.findById(id);
    }

    @PostMapping
    public ResponseEntity<MenuCategoryDto> create(@Valid @RequestBody MenuCategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.create(request));
    }

    @PutMapping("/{id}")
    public MenuCategoryDto update(@PathVariable Long id, @Valid @RequestBody MenuCategoryRequest request) {
        return categoryService.update(id, request);
    }

    @PatchMapping("/{id}/toggle-active")
    public MenuCategoryDto toggleActive(@PathVariable Long id) {
        return categoryService.toggleActive(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
