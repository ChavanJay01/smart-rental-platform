package com.rentease.service;

import com.rentease.dto.MaintenanceCommentRequest;
import com.rentease.dto.MaintenanceCommentResponse;
import com.rentease.dto.MaintenanceRequest;
import com.rentease.dto.MaintenanceResponse;
import com.rentease.dto.MaintenanceStatusUpdateRequest;
import com.rentease.dto.PageResponse;
import com.rentease.entity.*;
import com.rentease.exception.BadRequestException;
import com.rentease.exception.ResourceNotFoundException;
import com.rentease.repository.MaintenanceCommentRepository;
import com.rentease.repository.MaintenanceTicketRepository;
import com.rentease.repository.LeaseRepository;
import com.rentease.repository.PropertyRepository;
import com.rentease.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaintenanceService {

    private final MaintenanceTicketRepository ticketRepository;
    private final MaintenanceCommentRepository commentRepository;
    private final PropertyRepository propertyRepository;
    private final LeaseRepository leaseRepository;
    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;
    private final PropertyAccessGuard accessGuard;
    private final NotificationService notificationService;

    @Transactional
    public MaintenanceResponse createTicket(MaintenanceRequest request) {
        User tenant = currentUserProvider.getCurrentUser();
        if (tenant.getRole() != Role.TENANT) {
            throw new BadRequestException("Only tenants can raise a maintenance ticket");
        }
        Property property = propertyRepository.findById(request.getPropertyId())
                .orElseThrow(() -> new ResourceNotFoundException("Property not found with id: " + request.getPropertyId()));

        if (!leaseRepository.existsByTenantIdAndPropertyIdAndStatus(tenant.getId(), property.getId(), LeaseStatus.ACTIVE)) {
            throw new BadRequestException("You can only raise maintenance tickets for a property you currently lease");
        }

        MaintenanceTicket ticket = MaintenanceTicket.builder()
                .tenant(tenant).property(property).title(request.getTitle()).category(request.getCategory())
                .description(request.getDescription())
                .priority(request.getPriority() != null ? request.getPriority() : MaintenancePriority.MEDIUM)
                .status(MaintenanceStatus.PENDING).build();

        MaintenanceTicket saved = ticketRepository.save(ticket);

        if (property.getManager() != null) {
            notificationService.notify(property.getManager(), "New maintenance ticket",
                    tenant.getName() + " reported an issue at \"" + property.getName() + "\": " + request.getTitle());
        }
        notificationService.notify(property.getOwner(), "New maintenance ticket",
                tenant.getName() + " reported an issue at \"" + property.getName() + "\": " + request.getTitle());

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<MaintenanceResponse> getMyTickets(int page, int size) {
        User tenant = currentUserProvider.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return toPageResponse(ticketRepository.findByTenantId(tenant.getId(), pageable));
    }

    @Transactional(readOnly = true)
    public PageResponse<MaintenanceResponse> getManagedTickets(int page, int size) {
        User actor = currentUserProvider.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by("dueAt").ascending());
        Page<MaintenanceTicket> result = actor.getRole() == Role.ADMIN
                ? ticketRepository.findAll(pageable)
                : ticketRepository.findByProperty_OwnerIdOrProperty_ManagerId(actor.getId(), actor.getId(), pageable);
        return toPageResponse(result);
    }

    @Transactional
    public MaintenanceResponse updateStatus(Long ticketId, MaintenanceStatusUpdateRequest request) {
        User actor = currentUserProvider.getCurrentUser();
        MaintenanceTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));
        accessGuard.assertCanManage(actor, ticket.getProperty());

        validateTransition(ticket.getStatus(), request.getStatus());

        ticket.setStatus(request.getStatus());
        if (request.getAssignedToId() != null) {
            User assignee = userRepository.findById(request.getAssignedToId())
                    .orElseThrow(() -> new BadRequestException("assignedToId does not reference a valid user"));
            ticket.setAssignedTo(assignee);
        }
        if (request.getInternalNotes() != null) {
            ticket.setInternalNotes(request.getInternalNotes());
        }

        MaintenanceTicket saved = ticketRepository.save(ticket);
        notificationService.notify(ticket.getTenant(), "Maintenance update",
                "Your ticket \"" + ticket.getTitle() + "\" is now " + request.getStatus() + ".");

        return toResponse(saved);
    }

    private void validateTransition(MaintenanceStatus current, MaintenanceStatus next) {
        boolean valid = switch (current) {
            case PENDING -> next == MaintenanceStatus.ASSIGNED || next == MaintenanceStatus.IN_PROGRESS;
            case ASSIGNED -> next == MaintenanceStatus.IN_PROGRESS;
            case IN_PROGRESS -> next == MaintenanceStatus.RESOLVED;
            case RESOLVED -> false;
        };
        if (!valid) {
            throw new BadRequestException("Cannot change ticket status from " + current + " to " + next);
        }
    }

    @Transactional
    public MaintenanceCommentResponse addComment(Long ticketId, MaintenanceCommentRequest request) {
        User actor = currentUserProvider.getCurrentUser();
        MaintenanceTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));
        assertCanParticipate(actor, ticket);

        MaintenanceComment comment = MaintenanceComment.builder()
                .ticket(ticket).author(actor).message(request.getMessage()).build();
        MaintenanceComment saved = commentRepository.save(comment);

        User recipient = actor.getId().equals(ticket.getTenant().getId())
                ? (ticket.getProperty().getManager() != null ? ticket.getProperty().getManager() : ticket.getProperty().getOwner())
                : ticket.getTenant();
        notificationService.notify(recipient, "New message on ticket \"" + ticket.getTitle() + "\"",
                actor.getName() + ": " + request.getMessage());

        return toCommentResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<MaintenanceCommentResponse> getComments(Long ticketId) {
        User actor = currentUserProvider.getCurrentUser();
        MaintenanceTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));
        assertCanParticipate(actor, ticket);
        return commentRepository.findByTicketIdOrderByCreatedAtAsc(ticketId)
                .stream().map(this::toCommentResponse).collect(Collectors.toList());
    }

    private void assertCanParticipate(User actor, MaintenanceTicket ticket) {
        if (actor.getRole() == Role.TENANT) {
            if (!actor.getId().equals(ticket.getTenant().getId())) {
                throw new BadRequestException("You can only view or comment on your own maintenance tickets");
            }
            return;
        }
        accessGuard.assertCanManage(actor, ticket.getProperty());
    }

    private MaintenanceCommentResponse toCommentResponse(MaintenanceComment comment) {
        return MaintenanceCommentResponse.builder().id(comment.getId())
                .authorId(comment.getAuthor().getId()).authorName(comment.getAuthor().getName())
                .authorRole(comment.getAuthor().getRole().name()).message(comment.getMessage())
                .createdAt(comment.getCreatedAt()).build();
    }

    private PageResponse<MaintenanceResponse> toPageResponse(Page<MaintenanceTicket> result) {
        List<MaintenanceResponse> content = result.getContent().stream().map(this::toResponse).collect(Collectors.toList());
        return PageResponse.<MaintenanceResponse>builder().content(content).page(result.getNumber()).size(result.getSize())
                .totalElements(result.getTotalElements()).totalPages(result.getTotalPages()).last(result.isLast()).build();
    }

    private MaintenanceResponse toResponse(MaintenanceTicket ticket) {
        boolean overdue = ticket.getStatus() != MaintenanceStatus.RESOLVED
                && ticket.getDueAt() != null && LocalDateTime.now().isAfter(ticket.getDueAt());
        return MaintenanceResponse.builder().id(ticket.getId()).propertyId(ticket.getProperty().getId())
                .propertyName(ticket.getProperty().getName()).tenantId(ticket.getTenant().getId())
                .tenantName(ticket.getTenant().getName()).title(ticket.getTitle()).category(ticket.getCategory())
                .description(ticket.getDescription()).priority(ticket.getPriority()).status(ticket.getStatus())
                .assignedToId(ticket.getAssignedTo() != null ? ticket.getAssignedTo().getId() : null)
                .assignedToName(ticket.getAssignedTo() != null ? ticket.getAssignedTo().getName() : null)
                .dueAt(ticket.getDueAt()).overdue(overdue).createdAt(ticket.getCreatedAt()).updatedAt(ticket.getUpdatedAt()).build();
    }
}
