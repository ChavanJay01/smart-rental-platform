package com.rentease.service;

import com.rentease.dto.NotificationResponse;
import com.rentease.dto.PageResponse;
import com.rentease.entity.Notification;
import com.rentease.entity.User;
import com.rentease.exception.ResourceNotFoundException;
import com.rentease.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final CurrentUserProvider currentUserProvider;

    @Transactional
    public void notify(User user, String title, String message) {
        notificationRepository.save(Notification.builder().user(user).title(title).message(message).isRead(false).build());
    }

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getMyNotifications(int page, int size) {
        User user = currentUserProvider.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size);
        Page<Notification> result = notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable);
        List<NotificationResponse> content = result.getContent().stream().map(this::toResponse).collect(Collectors.toList());
        return PageResponse.<NotificationResponse>builder().content(content).page(result.getNumber()).size(result.getSize())
                .totalElements(result.getTotalElements()).totalPages(result.getTotalPages()).last(result.isLast()).build();
    }

    @Transactional
    public NotificationResponse markAsRead(Long id) {
        User user = currentUserProvider.getCurrentUser();
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + id));
        if (!notification.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Notification not found with id: " + id);
        }
        notification.setRead(true);
        return toResponse(notificationRepository.save(notification));
    }

    @Transactional
    public void markAllAsRead() {
        User user = currentUserProvider.getCurrentUser();
        Pageable pageable = PageRequest.of(0, 500);
        notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable)
                .forEach(n -> { if (!n.isRead()) { n.setRead(true); notificationRepository.save(n); } });
    }

    public long getUnreadCount() {
        User user = currentUserProvider.getCurrentUser();
        return notificationRepository.countByUserIdAndIsReadFalse(user.getId());
    }

    private NotificationResponse toResponse(Notification notification) {
        return NotificationResponse.builder().id(notification.getId()).title(notification.getTitle())
                .message(notification.getMessage()).isRead(notification.isRead()).createdAt(notification.getCreatedAt()).build();
    }
}
