package com.example.backendspringproject.projections;

import com.example.backendspringproject.models.Product;

import java.util.List;

public interface CategoryProjection {
    Long getId();
    String getTitle();
    List<Product> getProducts();
}
