package com.example.backendspringproject.repository;

import com.example.backendspringproject.models.Category;
import com.example.backendspringproject.projections.CategoryProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    //save/update
    Category save(Category category);

//    Category findByTitle(String category);

    Optional<Category> findByCatTitle(String category);

    @Query("select c.id as id, c.title as title from Category c")
    List<CategoryProjection> findAllUsingProjection();
}
