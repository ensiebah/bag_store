package com.secondhand.bag_store.blog.service;

import com.secondhand.bag_store.blog.dto.BlogPostRequest;
import com.secondhand.bag_store.blog.dto.BlogPostResponse;
import com.secondhand.bag_store.blog.entity.BlogPost;
import com.secondhand.bag_store.blog.repository.BlogPostRepository;
import com.secondhand.bag_store.common.exception.BadRequestException;
import com.secondhand.bag_store.common.exception.ResourceNotFoundException;
import com.secondhand.bag_store.user.entity.User;
import com.secondhand.bag_store.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class BlogPostService {

    private final BlogPostRepository blogPostRepository;
    private final UserRepository userRepository;

    public BlogPostService(
            BlogPostRepository blogPostRepository,
            UserRepository userRepository
    ) {
        this.blogPostRepository = blogPostRepository;
        this.userRepository = userRepository;
    }

    // ---------- PUBLIC ----------

    @Transactional(readOnly = true)
    public Page<BlogPostResponse> getPublished(Pageable pageable) {

        return blogPostRepository
                .findByPublishedTrue(pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public BlogPostResponse getPublishedBySlug(String slug) {

        BlogPost post = blogPostRepository
                .findBySlugAndPublishedTrue(normalizeSlug(slug))
                .orElseThrow(() -> new ResourceNotFoundException("مطلب پیدا نشد"));

        return mapToResponse(post);
    }

    // ---------- ADMIN ----------

    @Transactional(readOnly = true)
    public Page<BlogPostResponse> getAll(Pageable pageable) {

        return blogPostRepository
                .findAll(pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public BlogPostResponse getById(Long id) {

        return mapToResponse(findEntity(id));
    }

    public BlogPostResponse create(BlogPostRequest request, String authorEmail) {

        String slug = normalizeSlug(request.getSlug());

        if (blogPostRepository.existsBySlug(slug)) {

            throw new BadRequestException("این اسلاگ قبلاً استفاده شده است");
        }

        User author = userRepository.findByEmail(authorEmail)
                .orElseThrow(() -> new ResourceNotFoundException("کاربر پیدا نشد"));

        BlogPost post = new BlogPost();
        post.setTitle(request.getTitle().trim());
        post.setSlug(slug);
        post.setExcerpt(request.getExcerpt());
        post.setContent(request.getContent());
        post.setCoverImageUrl(request.getCoverImageUrl());
        post.setAuthor(author);
        applyPublishState(post, request.isPublished());

        return mapToResponse(blogPostRepository.save(post));
    }

    public BlogPostResponse update(Long id, BlogPostRequest request) {

        BlogPost post = findEntity(id);

        String slug = normalizeSlug(request.getSlug());

        if (!post.getSlug().equals(slug) && blogPostRepository.existsBySlug(slug)) {

            throw new BadRequestException("این اسلاگ قبلاً استفاده شده است");
        }

        post.setTitle(request.getTitle().trim());
        post.setSlug(slug);
        post.setExcerpt(request.getExcerpt());
        post.setContent(request.getContent());
        post.setCoverImageUrl(request.getCoverImageUrl());
        applyPublishState(post, request.isPublished());

        return mapToResponse(blogPostRepository.save(post));
    }

    public void delete(Long id) {

        blogPostRepository.delete(findEntity(id));
    }

    private void applyPublishState(BlogPost post, boolean published) {

        // Stamp publishedAt the first time a post goes live, and only
        // then - flipping published on/off later doesn't reset it, so
        // "originally published on" stays meaningful.
        if (published && post.getPublishedAt() == null) {

            post.setPublishedAt(LocalDateTime.now());
        }

        post.setPublished(published);
    }

    private BlogPost findEntity(Long id) {

        return blogPostRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("مطلب پیدا نشد"));
    }

    private String normalizeSlug(String slug) {

        if (slug == null || slug.isBlank()) {

            throw new BadRequestException("اسلاگ الزامی است");
        }

        return slug.trim().toLowerCase();
    }

    private BlogPostResponse mapToResponse(BlogPost post) {

        return new BlogPostResponse(
                post.getId(),
                post.getTitle(),
                post.getSlug(),
                post.getExcerpt(),
                post.getContent(),
                post.getCoverImageUrl(),
                post.isPublished(),
                post.getPublishedAt(),
                post.getAuthor().getFirstName() + " " + post.getAuthor().getLastName(),
                post.getCreatedAt()
        );
    }
}
