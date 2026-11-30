package com.rentease.service;

import com.rentease.entity.*;
import com.rentease.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final PropertyRepository propertyRepository;
    private final BookingRepository bookingRepository;
    private final LeaseRepository leaseRepository;
    private final BillRepository billRepository;
    private final MaintenanceTicketRepository maintenanceTicketRepository;
    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;

    public Map<String, Object> getDashboard() {
        User actor = currentUserProvider.getCurrentUser();
        return switch (actor.getRole()) {
            case ADMIN -> adminDashboard();
            case PROPERTY_OWNER, PROPERTY_MANAGER -> managerOwnerDashboard(actor);
            case TENANT -> tenantDashboard(actor);
        };
    }

    private Map<String, Object> adminDashboard() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalTenants", userRepository.findByRole(Role.TENANT, Pageable.unpaged()).getTotalElements());
        stats.put("totalOwners", userRepository.findByRole(Role.PROPERTY_OWNER, Pageable.unpaged()).getTotalElements());
        stats.put("totalManagers", userRepository.findByRole(Role.PROPERTY_MANAGER, Pageable.unpaged()).getTotalElements());
        stats.put("totalProperties", propertyRepository.count());
        long occupied = propertyRepository.count() - propertyRepository.findAll().stream().filter(Property::isAvailable).count();
        stats.put("occupiedProperties", occupied);
        stats.put("totalBookings", bookingRepository.count());
        stats.put("pendingBookings", bookingRepository.countByStatus(BookingStatus.PENDING));
        stats.put("activeLeases", leaseRepository.findAll().stream().filter(l -> l.getStatus() == LeaseStatus.ACTIVE).count());
        stats.put("pendingMaintenanceTickets", maintenanceTicketRepository.countByStatus(MaintenanceStatus.PENDING));
        stats.put("totalRevenueCollected", billRepository.sumCollectedRevenue());
        return stats;
    }

    private Map<String, Object> managerOwnerDashboard(User actor) {
        Map<String, Object> stats = new LinkedHashMap<>();
        boolean isOwner = actor.getRole() == Role.PROPERTY_OWNER;
        long myProperties = isOwner
                ? propertyRepository.countByOwnerId(actor.getId())
                : propertyRepository.countByManagerId(actor.getId());
        stats.put("myProperties", myProperties);
        stats.put("pendingApplications", bookingRepository.findByProperty_OwnerIdOrProperty_ManagerId(
                actor.getId(), actor.getId(), Pageable.unpaged()).getContent().stream()
                .filter(b -> b.getStatus() == BookingStatus.PENDING).count());
        stats.put("activeLeases", leaseRepository.findByProperty_OwnerIdOrProperty_ManagerId(
                actor.getId(), actor.getId(), Pageable.unpaged()).getContent().stream()
                .filter(l -> l.getStatus() == LeaseStatus.ACTIVE).count());
        stats.put("openMaintenanceTickets", maintenanceTicketRepository.findByProperty_OwnerIdOrProperty_ManagerId(
                actor.getId(), actor.getId(), Pageable.unpaged()).getContent().stream()
                .filter(t -> t.getStatus() != MaintenanceStatus.RESOLVED).count());

        // Financial reporting is an owner/admin privilege - a manager operates properties
        // day-to-day but doesn't get visibility into the owner's revenue figures.
        stats.put("canViewFinancials", isOwner);
        if (isOwner) {
            BigDecimal revenue = billRepository.findByProperty_OwnerIdOrProperty_ManagerId(actor.getId(), actor.getId(), Pageable.unpaged())
                    .getContent().stream().filter(b -> b.getStatus() == BillStatus.PAID)
                    .map(Bill::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.put("totalRevenueCollected", revenue);
        }
        return stats;
    }

    private Map<String, Object> tenantDashboard(User actor) {
        Map<String, Object> stats = new LinkedHashMap<>();
        boolean hasActiveLease = leaseRepository.findByTenantId(actor.getId(), Pageable.unpaged())
                .getContent().stream().anyMatch(l -> l.getStatus() == LeaseStatus.ACTIVE);
        stats.put("hasActiveLease", hasActiveLease);
        stats.put("pendingApplications", bookingRepository.findByTenantId(actor.getId(), Pageable.unpaged())
                .getContent().stream().filter(b -> b.getStatus() == BookingStatus.PENDING).count());
        long unpaidBills = billRepository.findByTenantId(actor.getId(), Pageable.unpaged())
                .getContent().stream().filter(b -> b.getStatus() != BillStatus.PAID).count();
        stats.put("unpaidBills", unpaidBills);
        BigDecimal totalDue = billRepository.findByTenantId(actor.getId(), Pageable.unpaged())
                .getContent().stream().filter(b -> b.getStatus() != BillStatus.PAID)
                .map(Bill::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalDue", totalDue);
        stats.put("openMaintenanceTickets", maintenanceTicketRepository.findByTenantId(actor.getId(), Pageable.unpaged())
                .getContent().stream().filter(t -> t.getStatus() != MaintenanceStatus.RESOLVED).count());
        return stats;
    }
}
