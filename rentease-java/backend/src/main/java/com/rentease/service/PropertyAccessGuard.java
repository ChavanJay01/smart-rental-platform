package com.rentease.service;

import com.rentease.entity.Property;
import com.rentease.entity.Role;
import com.rentease.entity.User;
import com.rentease.exception.BadRequestException;
import org.springframework.stereotype.Component;

/**
 * Centralizes the resource-level authorization rule that appears throughout the spec:
 * a manager may only touch properties they're assigned to, an owner only their own,
 * and a tenant can never write to a property at all. ADMIN bypasses all of these.
 */
@Component
public class PropertyAccessGuard {

    public void assertCanManage(User actor, Property property) {
        if (actor.getRole() == Role.ADMIN) return;
        if (actor.getRole() == Role.PROPERTY_OWNER && property.getOwner().getId().equals(actor.getId())) return;
        if (actor.getRole() == Role.PROPERTY_MANAGER && property.getManager() != null
                && property.getManager().getId().equals(actor.getId())) return;
        throw new BadRequestException("You do not have permission to manage this property");
    }
}
