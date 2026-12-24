package com.secondhand.bag_store.inventory.controller;

import com.secondhand.bag_store.inventory.dto.InventoryMovementRequest;
import com.secondhand.bag_store.inventory.dto.InventoryMovementResponse;
import com.secondhand.bag_store.inventory.service.InventoryService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
@PreAuthorize("hasRole('ADMIN')")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(
            InventoryService inventoryService
    ) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/{variantId}/history")
    public ResponseEntity<Page<InventoryMovementResponse>> getHistory(
            @PathVariable Long variantId,
            @PageableDefault(size = 20)
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                inventoryService.getHistory(
                        variantId,
                        pageable
                )
        );
    }

    @PostMapping("/movements")
    public ResponseEntity<InventoryMovementResponse> recordMovement(
            @Valid @RequestBody InventoryMovementRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        inventoryService.recordMovement(
                                request
                        )
                );
    }
}