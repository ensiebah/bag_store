package com.secondhand.bag_store.blog.controller;

import com.secondhand.bag_store.blog.dto.BlogPostResponse;
import com.secondhand.bag_store.blog.service.BlogPostService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/blog")
public class BlogController {

    private final BlogPostService blogPostService;

    public BlogController(BlogPostService blogPostService) {
        this.blogPostService = blogPostService;
    }

    @GetMapping
    public ResponseEntity<Page<BlogPostResponse>> getPublished(
            @PageableDefault(size = 10, sort = "publishedAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(blogPostService.getPublished(pageable));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<BlogPostResponse> getBySlug(
            @PathVariable String slug
    ) {
        return ResponseEntity.ok(blogPostService.getPublishedBySlug(slug));
    }
}
