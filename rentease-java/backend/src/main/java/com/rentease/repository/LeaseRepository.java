package com.rentease.repository;

import com.rentease.entity.Lease;
import com.rentease.entity.LeaseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface LeaseRepository extends JpaRepository<Lease, Long> {
    Page<Lease> findByTenantId(Long tenantId, Pageable pageable);
    Page<Lease> findByProperty_OwnerIdOrProperty_ManagerId(Long ownerId, Long managerId, Pageable pageable);
    boolean existsByPropertyIdAndStatus(Long propertyId, LeaseStatus status);
    boolean existsByTenantIdAndPropertyIdAndStatus(Long tenantId, Long propertyId, LeaseStatus status);
    boolean existsByPropertyId(Long propertyId);
    List<Lease> findByStatusAndEndDateBefore(LeaseStatus status, LocalDate date);
    List<Lease> findByStatusAndEndDateBetween(LeaseStatus status, LocalDate start, LocalDate end);
}
