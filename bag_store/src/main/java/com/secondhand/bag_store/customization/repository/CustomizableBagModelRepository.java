package com.secondhand.bag_store.customization.repository;

import com.secondhand.bag_store.customization.entity.CustomizableBagModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CustomizableBagModelRepository extends JpaRepository<CustomizableBagModel, Long> {

    Optional<CustomizableBagModel> findBySlug(String slug);

    boolean existsBySlug(String slug);

    @Query(
            "SELECT m FROM CustomizableBagModel m " +
            "WHERE m.active = true ORDER BY m.displayOrder, m.id"
    )
    List<CustomizableBagModel> findAllActiveOrdered();
}
