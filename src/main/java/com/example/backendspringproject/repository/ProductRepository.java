package com.example.backendspringproject.repository;

import com.example.backendspringproject.models.Product;
import com.example.backendspringproject.projections.ProductProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.awt.print.Pageable;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {


    //Save
    Product save(Product product);
    //Get
    Optional<Product> findById(Long id);

    Product findByTitle(String title);

    // HQL
    @Query("select p from Product p where p.category.id =:categoryId")
    List<Product> getProductByCategoryId(@Param("categoryId")Long categoryId);

    // Native SQL Query
    @Query(value = "select * from product p where p.category_id =:categoryId", nativeQuery = true)
    List<Product> getProductByCategoryIdNative(@Param("categoryId")Long categoryId);

    // Projections using HQL
    @Query("select p.title as title, p.id as id from Product p where p.category.id = :categoryId")
    List<ProductProjection> findProductTitleAndIdByCategoryIdUsingProjections(@Param("categoryId") Long categoryId);

    //Get All
    Page<Product> findAll(Pageable pageable);

    //Delete
    void deleteById(Long id);

}
