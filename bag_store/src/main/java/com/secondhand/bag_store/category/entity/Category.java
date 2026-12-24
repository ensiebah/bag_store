package com.secondhand.bag_store.category.entity;

import com.secondhand.bag_store.common.entity.BaseEntity;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "categories",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_category_slug", columnNames = "slug")
        }
)

public class Category extends BaseEntity {
        @Column(nullable = false, length = 100)
        private String name;

        @Column(nullable = false, length = 120)
        private String slug;

        @Column(length = 500)
        private String description;

        @Column(length = 500)
        private String imageUrl;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "parent_id")
        private Category parent;

        @OneToMany(mappedBy = "parent")
        private List<Category> children = new ArrayList<>();

        @Column(nullable = false)
        private boolean active = true;

        public Category() {
        }

        public String getName() {
                return name;
        }

        public void setName(String name) {
                this.name = name;
        }

        public String getSlug() {
                return slug;
        }

        public void setSlug(String slug) {
                this.slug = slug;
        }

        public String getDescription() {
                return description;
        }

        public void setDescription(String description) {
                this.description = description;
        }

        public String getImageUrl() {
                return imageUrl;
        }

        public void setImageUrl(String imageUrl) {
                this.imageUrl = imageUrl;
        }

        public Category getParent() {
                return parent;
        }

        public void setParent(Category parent) {
                this.parent = parent;
        }

        public List<Category> getChildren() {
                return children;
        }

        public void setChildren(List<Category> children) {
                this.children = children;
        }

        public boolean isActive() {
                return active;
        }

        public void setActive(boolean active) {
                this.active = active;
        }
}
