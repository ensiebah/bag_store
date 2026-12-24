package com.secondhand.bag_store.cart.repository;

import com.secondhand.bag_store.cart.entity.CartItemCustomizationValue;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemCustomizationValueRepository
        extends JpaRepository<CartItemCustomizationValue, Long> {
}
