package com.secondhand.bag_store.content.controller;

import com.secondhand.bag_store.content.dto.SiteContentRequest;
import com.secondhand.bag_store.content.dto.SiteContentResponse;
import com.secondhand.bag_store.content.service.SiteContentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/content")
@PreAuthorize("hasRole('ADMIN')")
public class AdminSiteContentController {

    private final SiteContentService siteContentService;

    public AdminSiteContentController(SiteContentService siteContentService) {
        this.siteContentService = siteContentService;
    }

    @GetMapping
    public ResponseEntity<List<SiteContentResponse>> getAll() {
        return ResponseEntity.ok(siteContentService.getAllForAdmin());
    }

    @GetMapping("/{pageKey}")
    public ResponseEntity<SiteContentResponse> getByKey(@PathVariable String pageKey) {
        return ResponseEntity.ok(siteContentService.getByKey(pageKey));
    }

    @PutMapping("/{pageKey}")
    public ResponseEntity<SiteContentResponse> update(
            @PathVariable String pageKey,
            @Valid @RequestBody SiteContentRequest request
    ) {
        return ResponseEntity.ok(siteContentService.update(pageKey, request));
    }
}
