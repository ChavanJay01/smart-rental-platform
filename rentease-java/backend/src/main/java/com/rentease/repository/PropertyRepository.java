package com.rentease.repository;

import com.rentease.entity.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PropertyRepository extends JpaRepository<Property, Long>, JpaSpecificationExecutor<Property> {
    boolean existsByName(String name);
    java.util.Optional<Property> findByName(String name);
    long countByOwnerId(Long ownerId);
    long countByManagerId(Long managerId);
}
