package com.secondhand.bag_store.inventory.repository;

import com.secondhand.bag_store.inventory.entity.InventoryMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface InventoryMovementRepository
        extends JpaRepository<InventoryMovement, Long> {

    Page<InventoryMovement> findByVariantIdOrderByCreatedAtDesc(
            Long variantId,
            Pageable pageable
    );

    @Modifying
    @Query("""
            update ProductVariant v
            set v.stock = v.stock - :quantity
            where v.id = :variantId
              and v.stock >= :quantity
            """)
    int decreaseStockIfAvailable(
            @Param("variantId") Long variantId,
            @Param("quantity") int quantity
    );
}