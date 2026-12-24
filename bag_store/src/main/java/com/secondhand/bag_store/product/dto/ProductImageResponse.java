package com.secondhand.bag_store.product.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductImageResponse {
    private long id;
    private String imageUrl;
    private Integer displayOrder;
    private boolean mainImage;

}
