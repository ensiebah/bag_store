package com.secondhand.bag_store.category.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResponse {
    private long id;
    private String name;
    private String slug;
    private String description;
    private String imageUrl;
    private Long parentId;
    private boolean active;
}
