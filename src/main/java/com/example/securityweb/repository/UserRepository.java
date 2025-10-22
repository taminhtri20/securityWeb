package com.example.securityweb.repository;

import com.example.securityweb.entity.Products;
import com.example.securityweb.entity.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<Users, Long> {
    Optional<Users> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    Page<Users> findAllByEmailContainingIgnoreCaseAndFullNameContainingIgnoreCaseOrderByUpdatedAtDesc(
            String title,
            String description,
            Pageable pageable
    );
}
