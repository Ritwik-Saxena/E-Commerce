package com.example.backendspringproject.projections;

import com.example.backendspringproject.models.Category;

public interface ProductProjection {
    Long getId();
    String getTitle();
    String getDescription();
    Double getPrice();
    String getImageUrl();
    Category getCategory();
}
