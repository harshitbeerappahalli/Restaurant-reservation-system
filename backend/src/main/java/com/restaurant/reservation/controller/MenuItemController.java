package com.restaurant.reservation.controller;

import com.restaurant.reservation.dto.MenuItemDto;
import com.restaurant.reservation.dto.MenuItemRequest;
import com.restaurant.reservation.entity.AvailabilityStatus;
import com.restaurant.reservation.service.MenuItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu-items")
public class MenuItemController {

    private final MenuItemService menuItemService;

    public MenuItemController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    @GetMapping
    public List<MenuItemDto> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) AvailabilityStatus availabilityStatus
    ) {
        return menuItemService.findAll(search, categoryId, availabilityStatus);
    }

    @GetMapping("/{id}")
    public MenuItemDto getById(@PathVariable Long id) {
        return menuItemService.findById(id);
    }

    @PostMapping
    public ResponseEntity<MenuItemDto> create(@Valid @RequestBody MenuItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(menuItemService.create(request));
    }

    @PutMapping("/{id}")
    public MenuItemDto update(@PathVariable Long id, @Valid @RequestBody MenuItemRequest request) {
        return menuItemService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        menuItemService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
