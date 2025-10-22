package com.example.securityweb.repository;
import com.example.securityweb.entity.AuditLog;
import org.springframework.boot.autoconfigure.data.web.SpringDataWebProperties;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    Page<AuditLog> findAllByActionContainingIgnoreCaseAndUsernameContainingIgnoreCaseOrderByTimestampDesc(
            String action,
            String username,
            Pageable pageable
    );
}
