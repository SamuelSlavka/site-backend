package com.backend.api.wiki.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.backend.api.wiki.entity.Category;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends JpaRepository<Category, String> {
}
