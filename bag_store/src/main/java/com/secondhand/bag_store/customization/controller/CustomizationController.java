package com.secondhand.bag_store.customization.controller;

import com.secondhand.bag_store.customization.dto.CustomizableBagModelDetailResponse;
import com.secondhand.bag_store.customization.dto.CustomizableBagModelSummaryResponse;
import com.secondhand.bag_store.customization.service.CustomizationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customization")
public class CustomizationController {

    private final CustomizationService customizationService;

    public CustomizationController(CustomizationService customizationService) {
        this.customizationService = customizationService;
    }

    @GetMapping("/models")
    public ResponseEntity<List<CustomizableBagModelSummaryResponse>> getModels() {

        return ResponseEntity.ok(
                customizationService.getActiveModels()
        );
    }

    @GetMapping("/models/{slug}")
    public ResponseEntity<CustomizableBagModelDetailResponse> getModelConfiguration(
            @PathVariable String slug
    ) {
        return ResponseEntity.ok(
                customizationService.getModelConfiguration(slug)
        );
    }
}
