package com.example.securityweb.repository;

import com.example.securityweb.entity.Products;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Pageable;

public interface ProductRepository extends JpaRepository<Products, Long> {
    Page<Products> findAllByTitleContainingIgnoreCaseAndDescriptionContainingIgnoreCase(
            String title,
            String description,
            Pageable pageable
    );
}
