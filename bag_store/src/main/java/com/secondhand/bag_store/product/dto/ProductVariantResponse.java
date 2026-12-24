package com.secondhand.bag_store.product.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductVariantResponse {
    private long id;
    private String sku;
    private String color;
    private String colorHex;
    private String size;
    private BigDecimal additionalPrice;
    private Integer stock;
    private boolean active;
}
