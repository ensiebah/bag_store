package com.secondhand.bag_store.common.entity;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import java.time.LocalDateTime;

@MappedSuperclass

public class BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id ;

    @Column(nullable = false , updatable = false)
    private LocalDateTime createdAt ;

    @Column(nullable = false)
    private LocalDateTime updatedAt ;

    @PrePersist
    protected void onCreate(){
        LocalDateTime now = LocalDateTime.now() ;
        createdAt = now  ;
        updatedAt = now ;
    }

    @PreUpdate
    protected void onUpdate(){
        updatedAt = LocalDateTime.now() ;
    }

    public long getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
