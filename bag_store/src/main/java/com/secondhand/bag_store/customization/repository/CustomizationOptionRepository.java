package com.secondhand.bag_store.customization.repository;

import com.secondhand.bag_store.customization.entity.CustomizationOption;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomizationOptionRepository extends JpaRepository<CustomizationOption, Long> {
}
