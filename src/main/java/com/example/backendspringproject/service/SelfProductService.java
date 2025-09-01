package com.example.backendspringproject.service;

import com.example.backendspringproject.exceptions.ProductNotFoundException;
import com.example.backendspringproject.models.Category;
import com.example.backendspringproject.models.Product;
import com.example.backendspringproject.repository.CategoryRepository;
import com.example.backendspringproject.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service("selfProductService")
public class SelfProductService implements ProductService {

    private ProductRepository productRepository;
    private CategoryRepository categoryRepository;
    private RedisTemplate<String, Object> redisTemplate;

    public SelfProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public Product getSingleProduct(Long id) throws ProductNotFoundException {
        Product redisProduct = (Product) redisTemplate.opsForHash().get("Product", "Product_" + id);
        if (redisProduct != null) {
            // Cache Hit
            return redisProduct;
        }
        // Cache miss
        Optional<Product> p = productRepository.findById(id);

        if (p.isPresent()) {
            // Storing in cache
            redisTemplate.opsForHash().put("Product", "Product_" + id, p.get());
            return p.get();
        }
        throw new ProductNotFoundException("Product not found in DB with id=" + id);
    }

    @Override
    public Page<Product> getAllProducts(Integer pageNumber, Integer pageSize, String fieldName, Boolean sortAscending) throws ProductNotFoundException {
        Page<Product> products;
        if (sortAscending) {
            products = productRepository.findAll(PageRequest.of(pageNumber, pageSize, Sort.by(fieldName).ascending()));
        } else {
            products = productRepository.findAll(PageRequest.of(pageNumber, pageSize, Sort.by(fieldName).descending()));
        }

        if (!products.isEmpty()) {
            return products;
        }
        throw new ProductNotFoundException("No products available in DB to list");
    }

    @Override
    public Product createProduct(Long id, String title, String description, Double price, String categoryTitle, String imgUrl) {

        Product p = new Product();

        Optional<Category> currentCat = categoryRepository.findByCatTitle(categoryTitle);
        if (currentCat == null) {
            //Category not present in DB
            Category newCat = new Category();
            newCat.setTitle(categoryTitle);
            Category newRow = categoryRepository.save(newCat);
            p.setCategory(newRow);
        } else {
            p.setCategory(currentCat.get());
        }

        p.setTitle(title);
        p.setDescription(description);
        p.setPrice(price);
//        p.setCategory();
        p.setImageUrl(imgUrl);

        return productRepository.save(p);

    }



    @Override
    public Product updateProduct(Long id, String title, String description, Double price, String categoryTitle, String imgUrl) throws ProductNotFoundException {
//        Product p = new Product();
//        p.setId(id);
//        p.setTitle(title);
//        p.setDescription(description);
//        p.setPrice(price);
//        p.setImageUrl(imgUrl);
//
//        Optional<Category> currCat = categoryRepository.findByCatTitle(category);
//        if (currCat.isPresent()) {
//            p.setCategory(currCat.get());
//        }
//        else {
//            Category newCat = new Category();
//            newCat.setTitle(category);
//            categoryRepository.save(newCat);
//            p.setCategory(newCat);
//        }
//        productRepository.save(p);
//        return p;
        Optional<Product> product = productRepository.findById(id);
        if (product.isPresent()) {
            if (title != null) {
                product.get().setTitle(title);
            }
            if (price != null) {
                product.get().setPrice(price);
            }
            if (description != null) {
                product.get().setDescription(description);
            }
            if (imgUrl != null) {
                product.get().setImageUrl(imgUrl);
            }
            if (categoryTitle != null) {
                System.out.println("Got categoryTitle=" + categoryTitle);
                Optional<Category> currCategory = categoryRepository.findByCatTitle(categoryTitle);

                if (currCategory.isEmpty()) {
                    System.out.println("Creating new category with " + categoryTitle);
                    Category newCategory = new Category();
                    newCategory.setTitle(categoryTitle);
                    Category newRow = categoryRepository.save(newCategory);
                    product.get().setCategory(newRow);
                }
            }
            return productRepository.save(product.get());
        }
        throw new ProductNotFoundException("Product not found with id=" + id);
    }

    @Override
    public Product deleteProduct(Long id) throws ProductNotFoundException {
        Optional<Product> p = productRepository.findById(id);
        if(p.isPresent()) {
            productRepository.deleteById(id);
            return p.get();
        }
        throw new ProductNotFoundException("Product not found with id=" + id);

    }

}
