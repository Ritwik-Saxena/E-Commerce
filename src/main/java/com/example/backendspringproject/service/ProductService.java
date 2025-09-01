package com.example.backendspringproject.service;

import com.example.backendspringproject.exceptions.ProductNotFoundException;
import com.example.backendspringproject.models.Product;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface ProductService {
    Product getSingleProduct(Long id) throws ProductNotFoundException;
    Page<Product> getAllProducts(Integer pageNum, Integer pageSize, String fieldName, Boolean sortAscending) throws ProductNotFoundException;
    Product createProduct(Long id, String title, String description, Double price, String category, String imgUrl);
    Product deleteProduct(Long id) throws ProductNotFoundException;
    Product updateProduct(Long id, String title, String description, Double price, String category, String imgUrl) throws ProductNotFoundException;
}
