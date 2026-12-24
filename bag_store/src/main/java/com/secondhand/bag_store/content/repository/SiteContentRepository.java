package com.secondhand.bag_store.content.repository;

import com.secondhand.bag_store.content.entity.SiteContent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SiteContentRepository extends JpaRepository<SiteContent, Long> {

    Optional<SiteContent> findByPageKey(String pageKey);
}
