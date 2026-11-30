package com.rentease.repository;

import com.rentease.entity.MaintenanceComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaintenanceCommentRepository extends JpaRepository<MaintenanceComment, Long> {
    List<MaintenanceComment> findByTicketIdOrderByCreatedAtAsc(Long ticketId);
}
