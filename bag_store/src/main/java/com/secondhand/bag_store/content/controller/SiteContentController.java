package com.secondhand.bag_store.content.controller;

import com.secondhand.bag_store.content.dto.SiteContentResponse;
import com.secondhand.bag_store.content.service.SiteContentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/content")
public class SiteContentController {

    private final SiteContentService siteContentService;

    public SiteContentController(SiteContentService siteContentService) {
        this.siteContentService = siteContentService;
    }

    @GetMapping("/{pageKey}")
    public ResponseEntity<SiteContentResponse> getByKey(@PathVariable String pageKey) {
        return ResponseEntity.ok(siteContentService.getByKey(pageKey));
    }
}
