package com.secondhand.bag_store.product.entity;
import com.secondhand.bag_store.category.entity.Category;
import com.secondhand.bag_store.common.entity.BaseEntity;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "products",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_product_slug", columnNames = "slug")
        }
)
public class Product extends BaseEntity {
        @Column(nullable = false, length = 200)
        private String name;

        @Column(nullable = false, length = 220)
        private String slug;

        @Column(columnDefinition = "TEXT")
        private String description;

        @Column(nullable = false, precision = 15, scale = 2)
        private BigDecimal price;

        @Column(precision = 15, scale = 2)
        private BigDecimal discountedPrice;

        @Column(nullable = false)
        private boolean active = true;

        @Column(nullable = false)
        private boolean featured = false;

        @ManyToOne(fetch = FetchType.LAZY, optional = false)
        @JoinColumn(name = "category_id", nullable = false)
        private Category category;

        @Column(length = 100)
        private String brand;

        @Column(length = 100)
        private String material;

        @Column(length = 50)
        private String color;

        /**
         * رنگ واقعی (کد hex مثل #6b4f3a) که ادمین موقع ثبت محصول از
         * پالت رنگ انتخاب می‌کند. برای نمایش دایره‌ی رنگ در فیلتر
         * فروشگاه استفاده می‌شود تا مجبور نباشیم رنگ را از روی نام
         * فارسی حدس بزنیم.
         */
        @Column(length = 9)
        private String colorHex;

        @Column(length = 100)
        private String dimensions;

        @Column
        private Double weight;

        private double averageRating = 0.0;

        @Column(nullable = false)
        private Integer reviewCount = 0;

        @OneToMany(
                mappedBy = "product",
                cascade = CascadeType.ALL,
                orphanRemoval = true
        )
        private List<ProductImage> images = new ArrayList<>();

        @OneToMany(
                mappedBy = "product",
                cascade = CascadeType.ALL,
                orphanRemoval = true
        )
        private List<ProductVariant> variants = new ArrayList<>();

        public String getName() {
                return name;
        }

        public void setName(String name) {
                this.name = name;
        }

        public String getSlug() {
                return slug;
        }

        public void setSlug(String slug) {
                this.slug = slug;
        }

        public String getDescription() {
                return description;
        }

        public void setDescription(String description) {
                this.description = description;
        }

        public BigDecimal getPrice() {
                return price;
        }

        public void setPrice(BigDecimal price) {
                this.price = price;
        }

        public BigDecimal getDiscountedPrice() {
                return discountedPrice;
        }

        public void setDiscountedPrice(BigDecimal discountedPrice) {
                this.discountedPrice = discountedPrice;
        }

        public boolean isActive() {
                return active;
        }

        public void setActive(boolean active) {
                this.active = active;
        }

        public boolean isFeatured() {
                return featured;
        }

        public void setFeatured(boolean featured) {
                this.featured = featured;
        }

        public Category getCategory() {
                return category;
        }

        public void setCategory(Category category) {
                this.category = category;
        }

        public String getBrand() {
                return brand;
        }

        public void setBrand(String brand) {
                this.brand = brand;
        }

        public String getMaterial() {
                return material;
        }

        public void setMaterial(String material) {
                this.material = material;
        }

        public String getColor() {
                return color;
        }

        public void setColor(String color) {
                this.color = color;
        }

        public String getColorHex() {
                return colorHex;
        }

        public void setColorHex(String colorHex) {
                this.colorHex = colorHex;
        }

        public String getDimensions() {
                return dimensions;
        }

        public void setDimensions(String dimensions) {
                this.dimensions = dimensions;
        }

        public Double getWeight() {
                return weight;
        }

        public void setWeight(Double weight) {
                this.weight = weight;
        }

        public double getAverageRating() {
                return averageRating;
        }

        public void setAverageRating(double averageRating) {
                this.averageRating = averageRating;
        }

        public Integer getReviewCount() {
                return reviewCount;
        }

        public void setReviewCount(Integer reviewCount) {
                this.reviewCount = reviewCount;
        }

        public List<ProductImage> getImages() {
                return images;
        }

        public void setImages(List<ProductImage> images) {
                this.images = images;
        }

        public List<ProductVariant> getVariants() {
                return variants;
        }

        public void setVariants(List<ProductVariant> variants) {
                this.variants = variants;
        }

        public Product() {
        }
}
