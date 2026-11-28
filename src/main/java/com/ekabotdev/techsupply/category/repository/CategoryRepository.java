package com.ekabotdev.techsupply.category.repository;

import com.ekabotdev.techsupply.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long>{
    boolean existsByNameIgnoreCase(String name);
    Boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
