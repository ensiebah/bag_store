package com.secondhand.bag_store.blog.controller;

import com.secondhand.bag_store.blog.dto.BlogPostRequest;
import com.secondhand.bag_store.blog.dto.BlogPostResponse;
import com.secondhand.bag_store.blog.service.BlogPostService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/blog")
@PreAuthorize("hasRole('ADMIN')")
public class AdminBlogController {

    private final BlogPostService blogPostService;

    public AdminBlogController(BlogPostService blogPostService) {
        this.blogPostService = blogPostService;
    }

    @GetMapping
    public ResponseEntity<Page<BlogPostResponse>> getAll(
            @PageableDefault(size = 20, sort = "createdAt")
            Pageable pageable
    ) {
        return ResponseEntity.ok(blogPostService.getAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BlogPostResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(blogPostService.getById(id));
    }

    @PostMapping
    public ResponseEntity<BlogPostResponse> create(
            @Valid @RequestBody BlogPostRequest request,
            Authentication authentication
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(blogPostService.create(request, authentication.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BlogPostResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody BlogPostRequest request
    ) {
        return ResponseEntity.ok(blogPostService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        blogPostService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
