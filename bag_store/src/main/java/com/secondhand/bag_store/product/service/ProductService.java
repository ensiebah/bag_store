package com.secondhand.bag_store.product.service;

import com.secondhand.bag_store.category.entity.Category;
import com.secondhand.bag_store.category.repository.CategoryRepository;
import com.secondhand.bag_store.common.exception.BadRequestException;
import com.secondhand.bag_store.common.exception.ResourceNotFoundException;
import com.secondhand.bag_store.product.dto.ProductImageRequest;
import com.secondhand.bag_store.product.dto.ProductImageResponse;
import com.secondhand.bag_store.product.dto.ProductRequest;
import com.secondhand.bag_store.product.dto.ProductResponse;
import com.secondhand.bag_store.product.dto.ProductVariantRequest;
import com.secondhand.bag_store.product.dto.ProductVariantResponse;
import com.secondhand.bag_store.product.entity.Product;
import com.secondhand.bag_store.product.entity.ProductImage;
import com.secondhand.bag_store.product.entity.ProductVariant;
import com.secondhand.bag_store.product.repository.ProductImageRepository;
import com.secondhand.bag_store.product.repository.ProductRepository;
import com.secondhand.bag_store.product.repository.ProductSpecification;
import com.secondhand.bag_store.product.repository.ProductVariantRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.domain.Specification;
import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final ProductVariantRepository productVariantRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(
            ProductRepository productRepository,
            ProductImageRepository productImageRepository,
            ProductVariantRepository productVariantRepository,
            CategoryRepository categoryRepository
    ) {
        this.productRepository = productRepository;
        this.productImageRepository = productImageRepository;
        this.productVariantRepository = productVariantRepository;
        this.categoryRepository = categoryRepository;
    }


    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllActive(
            Pageable pageable
    ) {

        Specification<Product> specification =
                ProductSpecification.isActive();

        return productRepository
                .findAll(
                        specification,
                        pageable
                )
                .map(this::mapToResponse);
    }
    @Transactional(readOnly = true)
    public Page<ProductResponse> getByCategory(
            Long categoryId,
            Pageable pageable
    ) {

        if (categoryId == null) {
            throw new BadRequestException(
                    "شماره ی دسته بندی الزامی است"
            );
        }

        categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "دسته بندی پیدا نشد"
                        )
                );

        Specification<Product> specification =
                ProductSpecification.isActive();

        specification =
                specification.and(
                        ProductSpecification.category(
                                categoryId
                        )
                );

        return productRepository
                .findAll(
                        specification,
                        pageable
                )
                .map(this::mapToResponse);
    }
    @Transactional(readOnly = true)
    public Page<ProductResponse> search(
            String name,
            Pageable pageable
    ) {

        Specification<Product> specification =
                ProductSpecification.isActive();

        if (name != null && !name.isBlank()) {

            specification =
                    specification.and(
                            ProductSpecification.search(
                                    name
                            )
                    );
        }

        return productRepository
                .findAll(
                        specification,
                        pageable
                )
                .map(this::mapToResponse);
    }


    @Transactional(readOnly = true)
    public Page<ProductResponse> getByPriceRange(
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable
    ) {

        if (minPrice == null && maxPrice == null) {

            return getAllActive(pageable);
        }

        if (minPrice != null
                && minPrice.compareTo(
                BigDecimal.ZERO
        ) < 0) {

            throw new BadRequestException(
                    "کمترین قیمت نمیتواند منفی باشد"
            );
        }

        if (maxPrice != null
                && maxPrice.compareTo(
                BigDecimal.ZERO
        ) < 0) {

            throw new BadRequestException(
                    "بیشترین قیمت نمیتواند منفی باشد"
            );
        }

        if (minPrice != null
                && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {

            throw new BadRequestException(
                    "کمترین قیمت نمیتواند بیشتر از بیشترین قیمت باشد"
            );
        }

        Specification<Product> specification =
                ProductSpecification.isActive();

        if (minPrice != null) {

            specification =
                    specification.and(
                            ProductSpecification
                                    .priceGreaterThanOrEqual(
                                            minPrice
                                    )
                    );
        }

        if (maxPrice != null) {

            specification =
                    specification.and(
                            ProductSpecification
                                    .priceLessThanOrEqual(
                                            maxPrice
                                    )
                    );
        }

        return productRepository
                .findAll(
                        specification,
                        pageable
                )
                .map(this::mapToResponse);
    }


    @Transactional(readOnly = true)
    public Page<ProductResponse> getFeatured(
            Pageable pageable
    ) {

        Specification<Product> specification =
                ProductSpecification.isActive();

        specification =
                specification.and(
                        ProductSpecification.featured(true)
                );

        return productRepository
                .findAll(
                        specification,
                        pageable
                )
                .map(this::mapToResponse);
    }



    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {

        Product product =
                productRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "محصول پیدا نشد"
                                )
                        );

        if (!product.isActive()) {
            throw new ResourceNotFoundException(
                    "محصول پیدا نشد"
            );
        }

        return mapToResponse(product);
    }

    @Transactional(readOnly = true)
    public ProductResponse getBySlug(String slug) {

        if (slug == null || slug.isBlank()) {
            throw new BadRequestException(
                    "اسلاگ محصول الزامی است "
            );
        }

        Product product =
                productRepository.findBySlug(
                        slug.trim()
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "محصول پیدا نشد"
                        )
                );

        if (!product.isActive()) {
            throw new ResourceNotFoundException(
                    "محصول پیدا نشد"
            );
        }

        return mapToResponse(product);
    }

    public ProductResponse create(
            ProductRequest request
    ) {

        String normalizedSlug =
                normalizeSlug(request.getSlug());

        if (productRepository.existsBySlug(
                normalizedSlug
        )) {

            throw new BadRequestException(
                    "اسلاگ محوصل از قبل موجود است"
            );
        }

        Category category =
                categoryRepository.findById(
                        request.getCategoryId()
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "دسته بندی پیدا نشد"
                        )
                );

        validateProductData(
                request.getPrice(),
                request.getDiscountedPrice()
        );

        Product product =
                new Product();

        product.setName(
                request.getName().trim()
        );

        product.setSlug(
                normalizedSlug
        );

        product.setDescription(
                request.getDescription()
        );

        product.setPrice(
                request.getPrice()
        );

        product.setDiscountedPrice(
                request.getDiscountedPrice()
        );

        product.setActive(
                request.isActive()
        );

        product.setFeatured(
                request.isFeatured()
        );

        product.setCategory(
                category
        );

        product.setBrand(
                request.getBrand()
        );

        product.setMaterial(
                request.getMaterial()
        );

        product.setColor(
                request.getColor()
        );

        product.setColorHex(
                normalizeHex(request.getColorHex())
        );

        product.setDimensions(
                request.getDimensions()
        );

        product.setWeight(
                request.getWeight()
        );

        Product saved =
                productRepository.save(product);

        return mapToResponse(saved);
    }

    public ProductResponse update(
            Long id,
            ProductRequest request
    ) {

        Product product =
                productRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "محصول پیدا نشد"
                                )
                        );

        String normalizedSlug =
                normalizeSlug(request.getSlug());

        if (!product.getSlug().equals(normalizedSlug)
                && productRepository.existsBySlug(
                normalizedSlug
        )) {

            throw new BadRequestException(
                    "اسلاگ محوصل از قبل موجود است"
            );
        }

        Category category =
                categoryRepository.findById(
                        request.getCategoryId()
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "دسته بندی پیدا نشد"
                        )
                );

        validateProductData(
                request.getPrice(),
                request.getDiscountedPrice()
        );

        product.setName(
                request.getName().trim()
        );

        product.setSlug(
                normalizedSlug
        );

        product.setDescription(
                request.getDescription()
        );

        product.setPrice(
                request.getPrice()
        );

        product.setDiscountedPrice(
                request.getDiscountedPrice()
        );

        product.setActive(
                request.isActive()
        );

        product.setFeatured(
                request.isFeatured()
        );

        product.setCategory(
                category
        );

        product.setBrand(
                request.getBrand()
        );

        product.setMaterial(
                request.getMaterial()
        );

        product.setColor(
                request.getColor()
        );

        product.setColorHex(
                normalizeHex(request.getColorHex())
        );

        product.setDimensions(
                request.getDimensions()
        );

        product.setWeight(
                request.getWeight()
        );

        Product updated =
                productRepository.save(product);

        return mapToResponse(updated);
    }

    public ProductImageResponse addImage(
            Long productId,
            ProductImageRequest request
    ) {

        Product product =
                productRepository.findById(productId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "محصول پیدا نشد"
                                )
                        );

        if (!product.isActive()) {
            throw new BadRequestException(
                    "به محصول غیرفعال نمیشود عکس افزود"
            );
        }

        if (request.getImageUrl() == null
                || request.getImageUrl().isBlank()) {

            throw new BadRequestException(
                    "آدرس عکس نیاز است"
            );
        }

        if (request.isMainImage()) {

            List<ProductImage> images =
                    productImageRepository
                            .findByProductIdOrderByDisplayOrderAsc(
                                    productId
                            );

            images.forEach(image ->
                    image.setMainImage(false)
            );
        }

        ProductImage image =
                new ProductImage();

        image.setImageUrl(
                request.getImageUrl().trim()
        );

        image.setDisplayOrder(
                request.getDisplayOrder()
        );

        image.setMainImage(
                request.isMainImage()
        );

        image.setProduct(
                product
        );

        ProductImage saved =
                productImageRepository.save(image);

        return mapImageToResponse(saved);
    }

    public void deleteImage(
            Long imageId
    ) {

        ProductImage image =
                productImageRepository.findById(
                        imageId
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "عکس محصول یافت نشد"
                        )
                );

        productImageRepository.delete(image);
    }

    public ProductVariantResponse addVariant(
            Long productId,
            ProductVariantRequest request
    ) {

        Product product =
                productRepository.findById(productId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "محصول پیدا نشد"
                                )
                        );

        if (!product.isActive()) {
            throw new BadRequestException(
                    "تنوع نمیتوان به محصول غیرفعال افزوود"
            );
        }

        String sku =
                request.getSku().trim();

        if (productVariantRepository.existsBySku(sku)) {
            throw new BadRequestException(
                    "SKU already exists"
            );
        }

        validateVariantData(
                request.getAdditionalPrice(),
                request.getStock()
        );

        ProductVariant variant =
                new ProductVariant();

        variant.setSku(sku);
        variant.setColor(request.getColor());
        variant.setColorHex(normalizeHex(request.getColorHex()));
        variant.setSize(request.getSize());
        variant.setAdditionalPrice(
                request.getAdditionalPrice()
        );
        variant.setStock(
                request.getStock()
        );
        variant.setActive(
                request.isActive()
        );
        variant.setProduct(
                product
        );

        ProductVariant saved =
                productVariantRepository.save(
                        variant
                );

        return mapVariantToResponse(saved);
    }

    public ProductVariantResponse updateVariant(
            Long variantId,
            ProductVariantRequest request
    ) {

        ProductVariant variant =
                productVariantRepository.findById(
                        variantId
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "نوع محصول پیدا نشد"
                        )
                );

        String sku =
                request.getSku().trim();

        if (!variant.getSku().equals(sku)
                && productVariantRepository.existsBySku(
                sku
        )) {

            throw new BadRequestException(
                    "SKU already exists"
            );
        }

        validateVariantData(
                request.getAdditionalPrice(),
                request.getStock()
        );

        variant.setSku(sku);
        variant.setColor(request.getColor());
        variant.setColorHex(normalizeHex(request.getColorHex()));
        variant.setSize(request.getSize());
        variant.setAdditionalPrice(
                request.getAdditionalPrice()
        );
        variant.setStock(
                request.getStock()
        );
        variant.setActive(
                request.isActive()
        );

        ProductVariant updated =
                productVariantRepository.save(
                        variant
                );

        return mapVariantToResponse(updated);
    }

    public void deleteVariant(
            Long variantId
    ) {

        ProductVariant variant =
                productVariantRepository.findById(
                        variantId
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "نوع محصول پیدا نشد"
                        )
                );

        /*
         * Do not physically delete product variants
         * that may already belong to historical orders.
         */
        variant.setActive(false);

        productVariantRepository.save(variant);
    }

    public void deleteProduct(
            Long id
    ) {

        Product product =
                productRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "محصول پیدا نشد"
                                )
                        );

        /*
         * Soft delete.
         * We keep the product because old orders/reviews
         * may still reference it.
         */
        product.setActive(false);
        product.setFeatured(false);

        productRepository.save(product);
    }

    private void validateProductData(
            BigDecimal price,
            BigDecimal discountedPrice
    ) {

        if (price == null
                || price.compareTo(BigDecimal.ZERO) < 0) {

            throw new BadRequestException(
                    "قیمت محصول باید مثبت باشد"
            );
        }

        if (discountedPrice != null) {

            if (discountedPrice.compareTo(
                    BigDecimal.ZERO
            ) < 0) {

                throw new BadRequestException(
                        "مقدار تخفیف نمیتواند منفی باشد"
                );
            }

            if (discountedPrice.compareTo(price) > 0) {

                throw new BadRequestException(
                        "مقدار تخفیف نمیتواند بیشتر  از قیمت محصول باشد"
                );
            }
        }
    }

    private void validateVariantData(
            BigDecimal additionalPrice,
            Integer stock
    ) {

        if (additionalPrice != null
                && additionalPrice.compareTo(
                BigDecimal.ZERO
        ) < 0) {

            throw new BadRequestException(
                    "هزینه ی اضافه نمیتواند منفی باشد"
            );
        }

        if (stock == null || stock < 0) {

            throw new BadRequestException(
                    "مقدار موجود در انبار نمیتواند منفی باشد"
            );
        }
    }

    private String normalizeSlug(
            String slug
    ) {

        if (slug == null || slug.isBlank()) {

            throw new BadRequestException(
                    "اسلاگ محصول الزامی است"
            );
        }

        return slug.trim()
                .toLowerCase();
    }

    private ProductResponse mapToResponse(
            Product product
    ) {

        List<ProductImageResponse> images =
                product.getImages()
                        .stream()
                        .map(this::mapImageToResponse)
                        .toList();

        List<ProductVariantResponse> variants =
                product.getVariants()
                        .stream()
                        .map(this::mapVariantToResponse)
                        .toList();

        Long categoryId = null;
        String categoryName = null;

        if (product.getCategory() != null) {

            categoryId =
                    product.getCategory().getId();

            categoryName =
                    product.getCategory().getName();
        }

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getSlug(),
                product.getDescription(),
                product.getPrice(),
                product.getDiscountedPrice(),
                product.isActive(),
                product.isFeatured(),
                categoryId,
                categoryName,
                product.getBrand(),
                product.getMaterial(),
                product.getColor(),
                product.getColorHex(),
                product.getDimensions(),
                product.getWeight(),
                product.getAverageRating(),
                product.getReviewCount(),
                images,
                variants,
                product.getCreatedAt()
        );
    }

    private ProductImageResponse mapImageToResponse(
            ProductImage image
    ) {

        return new ProductImageResponse(
                image.getId(),
                image.getImageUrl(),
                image.getDisplayOrder(),
                image.isMainImage()
        );
    }

    private ProductVariantResponse mapVariantToResponse(
            ProductVariant variant
    ) {

        return new ProductVariantResponse(
                variant.getId(),
                variant.getSku(),
                variant.getColor(),
                variant.getColorHex(),
                variant.getSize(),
                variant.getAdditionalPrice(),
                variant.getStock(),
                variant.isActive()
        );
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> findProducts(
            String search,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String brand,
            String color,
            String material,
            Boolean featured,
            Pageable pageable
    ) {

        if (minPrice != null
                && minPrice.compareTo(
                BigDecimal.ZERO
        ) < 0) {

            throw new BadRequestException(
                    "کمترین قیمت نمیتواند منفی باشد"
            );
        }

        if (maxPrice != null
                && maxPrice.compareTo(
                BigDecimal.ZERO
        ) < 0) {

            throw new BadRequestException(
                    "بیشترین قیمت نمیتواند منفی باشد"
            );
        }

        if (minPrice != null
                && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {

            throw new BadRequestException(
                    "کمترین قیمت نمیتواند بیشتر از بیشترین قیمت باشد"
            );
        }

        Specification<Product> specification =
                ProductSpecification.isActive();

        if (categoryId != null) {

            specification =
                    specification.and(
                            ProductSpecification.category(
                                    categoryId
                            )
                    );
        }

        if (search != null
                && !search.isBlank()) {

            specification =
                    specification.and(
                            ProductSpecification.search(
                                    search
                            )
                    );
        }

        if (brand != null
                && !brand.isBlank()) {

            specification =
                    specification.and(
                            ProductSpecification.brand(
                                    brand
                            )
                    );
        }

        if (color != null
                && !color.isBlank()) {

            specification =
                    specification.and(
                            ProductSpecification.color(
                                    color
                            )
                    );
        }

        if (material != null
                && !material.isBlank()) {

            specification =
                    specification.and(
                            ProductSpecification.material(
                                    material
                            )
                    );
        }

        if (featured != null) {

            specification =
                    specification.and(
                            ProductSpecification.featured(
                                    featured
                            )
                    );
        }

        if (minPrice != null) {

            specification =
                    specification.and(
                            ProductSpecification
                                    .priceGreaterThanOrEqual(
                                            minPrice
                                    )
                    );
        }

        if (maxPrice != null) {

            specification =
                    specification.and(
                            ProductSpecification
                                    .priceLessThanOrEqual(
                                            maxPrice
                                    )
                    );
        }

        return productRepository
                .findAll(
                        specification,
                        pageable
                )
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public java.util.Map<String, Object> getFilterOptions() {

        // رنگ‌ها را از دو منبع جمع می‌کنیم: رنگ اصلی محصول و رنگ
        // واریانت‌ها. محصولی که چند رنگ دارد رنگ‌هایش در واریانت‌هاست،
        // پس بدون این ادغام فقط یکی از رنگ‌هایش در فیلتر دیده می‌شد.
        // اولین hex غیرخالی برای هر نام رنگ برنده است.
        java.util.Map<String, String> mergedColors = new java.util.LinkedHashMap<>();

        java.util.List<Object[]> allColorRows = new java.util.ArrayList<>();
        allColorRows.addAll(productRepository.findDistinctColorsWithHex());
        allColorRows.addAll(productRepository.findDistinctVariantColorsWithHex());

        for (Object[] row : allColorRows) {

            String name = (String) row[0];
            String hex = (String) row[1];

            if (name == null || name.isBlank()) {
                continue;
            }

            String existing = mergedColors.get(name);

            if (existing == null || (existing.isBlank() && hex != null)) {
                mergedColors.put(name, hex);
            }
        }

        java.util.List<java.util.Map<String, String>> colorOptions =
                mergedColors.entrySet()
                        .stream()
                        .sorted(java.util.Map.Entry.comparingByKey())
                        .map(entry -> {
                            java.util.Map<String, String> option =
                                    new java.util.LinkedHashMap<>();
                            option.put("name", entry.getKey());
                            option.put("hex", entry.getValue());
                            return option;
                        })
                        .toList();

        java.util.Map<String, Object> options = new java.util.LinkedHashMap<>();
        options.put("colors", colorOptions.stream().map(c -> c.get("name")).toList());
        options.put("colorOptions", colorOptions);
        options.put("materials", productRepository.findDistinctMaterials());
        options.put("brands", productRepository.findDistinctBrands());

        return options;
    }

    /**
     * کد رنگ را تمیز می‌کند: فاصله‌ها حذف، حروف کوچک، و رشته‌ی خالی
     * تبدیل به null می‌شود تا در دیتابیس به‌جای "" مقدار خالی واقعی
     * ذخیره شود.
     */
    private String normalizeHex(String hex) {

        if (hex == null) {
            return null;
        }

        String trimmed = hex.trim().toLowerCase();

        return trimmed.isEmpty() ? null : trimmed;
    }
}