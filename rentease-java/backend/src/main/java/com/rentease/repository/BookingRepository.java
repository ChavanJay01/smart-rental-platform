package com.rentease.repository;

import com.rentease.entity.Booking;
import com.rentease.entity.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    Page<Booking> findByTenantId(Long tenantId, Pageable pageable);
    Page<Booking> findByProperty_OwnerIdOrProperty_ManagerId(Long ownerId, Long managerId, Pageable pageable);
    boolean existsByTenantIdAndPropertyIdAndStatus(Long tenantId, Long propertyId, BookingStatus status);
    boolean existsByPropertyIdAndStatus(Long propertyId, BookingStatus status);
    boolean existsByPropertyId(Long propertyId);
    long countByStatus(BookingStatus status);
}
