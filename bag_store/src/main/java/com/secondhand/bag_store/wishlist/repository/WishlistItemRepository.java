package com.secondhand.bag_store.wishlist.repository;
import com.secondhand.bag_store.wishlist.entity.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {
    // Enforces "a product shouldn't appear twice in the same wishlist"
    // at the service layer, before insert (the DB-level uk_wishlist_product
    // unique constraint is the second line of defense).
    boolean existsByWishlistIdAndProductId(Long wishlistId, Long productId);

    Optional<WishlistItem> findByWishlistIdAndProductId(Long wishlistId, Long productId);

    List<WishlistItem> findByWishlistId(Long wishlistId);

}
