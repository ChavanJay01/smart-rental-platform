package com.rentease.repository;

import com.rentease.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Page<Payment> findByTenantId(Long tenantId, Pageable pageable);
    boolean existsByBillId(Long billId);
    java.util.Optional<Payment> findByBillId(Long billId);
}
