package com.restaurant.reservation.controller;

import com.restaurant.reservation.dto.DiningTableDto;
import com.restaurant.reservation.dto.DiningTableRequest;
import com.restaurant.reservation.entity.TableStatus;
import com.restaurant.reservation.service.DiningTableService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dining-tables")
public class DiningTableController {

    private final DiningTableService diningTableService;

    public DiningTableController(DiningTableService diningTableService) {
        this.diningTableService = diningTableService;
    }

    @GetMapping
    public List<DiningTableDto> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sectionName,
            @RequestParam(required = false) TableStatus tableStatus
    ) {
        return diningTableService.findAll(search, sectionName, tableStatus);
    }

    @GetMapping("/{id}")
    public DiningTableDto getById(@PathVariable Long id) {
        return diningTableService.findById(id);
    }

    @PostMapping
    public ResponseEntity<DiningTableDto> create(@Valid @RequestBody DiningTableRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(diningTableService.create(request));
    }

    @PutMapping("/{id}")
    public DiningTableDto update(@PathVariable Long id, @Valid @RequestBody DiningTableRequest request) {
        return diningTableService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        diningTableService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
