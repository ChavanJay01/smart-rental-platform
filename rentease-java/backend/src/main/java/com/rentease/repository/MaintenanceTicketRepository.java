package com.rentease.repository;

import com.rentease.entity.MaintenanceStatus;
import com.rentease.entity.MaintenanceTicket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaintenanceTicketRepository extends JpaRepository<MaintenanceTicket, Long> {
    Page<MaintenanceTicket> findByTenantId(Long tenantId, Pageable pageable);
    Page<MaintenanceTicket> findByProperty_OwnerIdOrProperty_ManagerId(Long ownerId, Long managerId, Pageable pageable);
    boolean existsByPropertyId(Long propertyId);
    long countByStatus(MaintenanceStatus status);
}
