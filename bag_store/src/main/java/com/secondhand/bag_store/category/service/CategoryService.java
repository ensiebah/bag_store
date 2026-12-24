package com.secondhand.bag_store.category.service;

import com.secondhand.bag_store.category.dto.CategoryRequest;
import com.secondhand.bag_store.category.dto.CategoryResponse;
import com.secondhand.bag_store.category.entity.Category;
import com.secondhand.bag_store.category.repository.CategoryRepository;
import com.secondhand.bag_store.common.exception.BadRequestException;
import com.secondhand.bag_store.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(
            CategoryRepository categoryRepository
    ) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {

        return categoryRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getActiveCategories() {

        return categoryRepository
                .findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getRootCategories() {

        return categoryRepository
                .findByParentIsNull()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getChildren(
            Long parentId
    ) {

        categoryRepository.findById(parentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Parent category not found"
                        )
                );

        return categoryRepository
                .findByParentId(parentId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getById(
            Long id
    ) {

        Category category =
                categoryRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Category not found"
                                )
                        );

        return mapToResponse(category);
    }

    @Transactional(readOnly = true)
    public CategoryResponse getBySlug(
            String slug
    ) {

        if (slug == null || slug.isBlank()) {
            throw new BadRequestException(
                    "Category slug is required"
            );
        }

        Category category =
                categoryRepository
                        .findBySlug(
                                slug.trim().toLowerCase()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Category not found"
                                )
                        );

        return mapToResponse(category);
    }

    public CategoryResponse create(
            CategoryRequest request
    ) {

        String slug =
                normalizeSlug(request.getSlug());

        if (categoryRepository.existsBySlug(slug)) {

            throw new BadRequestException(
                    "Category slug already exists"
            );
        }

        Category category =
                new Category();

        category.setName(
                request.getName().trim()
        );

        category.setSlug(slug);

        category.setDescription(
                request.getDescription()
        );

        category.setImageUrl(
                request.getImageUrl()
        );

        category.setActive(
                request.isActive()
        );

        if (request.getParentId() != null) {

            Category parent =
                    categoryRepository
                            .findById(
                                    request.getParentId()
                            )
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Parent category not found"
                                    )
                            );

            if (!parent.isActive()) {

                throw new BadRequestException(
                        "Parent category is inactive"
                );
            }

            category.setParent(parent);
        }

        Category saved =
                categoryRepository.save(category);

        return mapToResponse(saved);
    }

    public CategoryResponse update(
            Long id,
            CategoryRequest request
    ) {

        Category category =
                categoryRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Category not found"
                                )
                        );

        String slug =
                normalizeSlug(request.getSlug());

        if (!category.getSlug().equals(slug)
                && categoryRepository.existsBySlug(slug)) {

            throw new BadRequestException(
                    "Category slug already exists"
            );
        }

        if (request.getParentId() != null
                && request.getParentId().equals(id)) {

            throw new BadRequestException(
                    "Category cannot be its own parent"
            );
        }

        category.setName(
                request.getName().trim()
        );

        category.setSlug(slug);

        category.setDescription(
                request.getDescription()
        );

        category.setImageUrl(
                request.getImageUrl()
        );

        category.setActive(
                request.isActive()
        );

        if (request.getParentId() == null) {

            category.setParent(null);

        } else {

            Category parent =
                    categoryRepository
                            .findById(
                                    request.getParentId()
                            )
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Parent category not found"
                                    )
                            );

            if (!parent.isActive()) {

                throw new BadRequestException(
                        "Parent category is inactive"
                );
            }

            category.setParent(parent);
        }

        Category updated =
                categoryRepository.save(category);

        return mapToResponse(updated);
    }

    public void delete(
            Long id
    ) {

        Category category =
                categoryRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Category not found"
                                )
                        );

        /*
         * Soft delete.
         */
        category.setActive(false);

        categoryRepository.save(category);
    }

    private String normalizeSlug(
            String slug
    ) {

        if (slug == null || slug.isBlank()) {

            throw new BadRequestException(
                    "Category slug is required"
            );
        }

        return slug.trim()
                .toLowerCase();
    }

    private CategoryResponse mapToResponse(
            Category category
    ) {

        Long parentId = null;

        if (category.getParent() != null) {
            parentId =
                    category.getParent().getId();
        }

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getImageUrl(),
                parentId,
                category.isActive()
        );
    }
}