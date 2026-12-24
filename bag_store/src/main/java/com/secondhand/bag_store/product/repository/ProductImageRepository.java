package com.secondhand.bag_store.product.repository;
import com.secondhand.bag_store.product.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
public interface ProductImageRepository extends JpaRepository<ProductImage, Long>  {
    // OrderBy in the method name -> ORDER BY display_order ASC in the generated SQL.
    List<ProductImage> findByProductIdOrderByDisplayOrderAsc(Long productId);
}
