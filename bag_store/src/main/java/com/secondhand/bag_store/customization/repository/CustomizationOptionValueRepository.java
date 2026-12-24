package com.secondhand.bag_store.customization.repository;

import com.secondhand.bag_store.customization.entity.CustomizationOptionValue;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomizationOptionValueRepository extends JpaRepository<CustomizationOptionValue, Long> {
}
