package com.rentease.repository;

import com.rentease.entity.Bill;
import com.rentease.entity.BillStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BillRepository extends JpaRepository<Bill, Long> {
    Page<Bill> findByTenantId(Long tenantId, Pageable pageable);
    Page<Bill> findByProperty_OwnerIdOrProperty_ManagerId(Long ownerId, Long managerId, Pageable pageable);
    boolean existsByPropertyId(Long propertyId);
    List<Bill> findByStatusAndDueDateBefore(BillStatus status, LocalDate date);

    @org.springframework.data.jpa.repository.Query(
        "select coalesce(sum(b.amount + b.lateFee - b.discount), 0) from Bill b where b.status = 'PAID'")
    java.math.BigDecimal sumCollectedRevenue();
}
