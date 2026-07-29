package com.akram.blogplatformv2.repository;

import com.akram.blogplatformv2.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category,Long> {
}
