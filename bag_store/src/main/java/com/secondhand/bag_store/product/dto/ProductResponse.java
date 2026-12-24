package com.secondhand.bag_store.product.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private long id;
    private String name;
    private String slug;
    private String description;
    private BigDecimal price;
    private BigDecimal discountedPrice;
    private boolean active;
    private boolean featured;
    private Long categoryId;
    private String categoryName;
    private String brand;
    private String material;
    private String color;
    private String colorHex;
    private String dimensions;
    private Double weight;
    private double averageRating;
    private Integer reviewCount;
    private List<ProductImageResponse> images = new ArrayList<>();
    private List<ProductVariantResponse> variants = new ArrayList<>();
    private LocalDateTime createdAt;

}
