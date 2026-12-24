package com.secondhand.bag_store.category.repository;
import com.secondhand.bag_store.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category , Long>{
    Optional<Category> findBySlug(String slug) ;
    boolean existsBySlug(String slug) ;
    // Top-level categories: ones with no parent.
    List<Category> findByParentIsNull() ;

    List<Category> findByParentId(Long parentId) ;

    List<Category> findByActiveTrue() ;
}
