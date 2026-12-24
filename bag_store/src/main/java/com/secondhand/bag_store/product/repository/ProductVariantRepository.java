package com.secondhand.bag_store.product.repository;
import com.secondhand.bag_store.product.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long>{
    List<ProductVariant> findByProductId(Long productId);

    Optional<ProductVariant> findBySku(String sku);

    boolean existsBySku(String sku);
}
