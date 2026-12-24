package com.secondhand.bag_store.product.repository;

import com.secondhand.bag_store.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProductRepository
        extends JpaRepository<Product, Long>,
        JpaSpecificationExecutor<Product> {

    Optional<Product> findBySlug(String slug);

    boolean existsBySlug(String slug);

    @Query(
            "SELECT DISTINCT p.color FROM Product p " +
            "WHERE p.active = true AND p.color IS NOT NULL ORDER BY p.color"
    )
    List<String> findDistinctColors();

    /*
     * Color name paired with the hex an admin picked for it, so the
     * shop filter can draw a real swatch instead of guessing the color
     * from the Persian name. Grouped by name so one row comes back per
     * color; MIN(colorHex) just picks a deterministic hex when two
     * products share a color name but were saved with slightly
     * different hexes.
     */
    @Query(
            "SELECT p.color, MIN(p.colorHex) FROM Product p " +
            "WHERE p.active = true AND p.color IS NOT NULL " +
            "GROUP BY p.color ORDER BY p.color"
    )
    List<Object[]> findDistinctColorsWithHex();

    /*
     * Same as above but for variant colors. A product with two colors
     * stores them as variants, so the shop filter has to union both
     * sources or multi-color products only ever show one swatch.
     */
    @Query(
            "SELECT v.color, MIN(v.colorHex) FROM ProductVariant v " +
            "WHERE v.active = true AND v.product.active = true " +
            "AND v.color IS NOT NULL " +
            "GROUP BY v.color ORDER BY v.color"
    )
    List<Object[]> findDistinctVariantColorsWithHex();

    @Query(
            "SELECT DISTINCT p.material FROM Product p " +
            "WHERE p.active = true AND p.material IS NOT NULL ORDER BY p.material"
    )
    List<String> findDistinctMaterials();

    @Query(
            "SELECT DISTINCT p.brand FROM Product p " +
            "WHERE p.active = true AND p.brand IS NOT NULL ORDER BY p.brand"
    )
    List<String> findDistinctBrands();
}