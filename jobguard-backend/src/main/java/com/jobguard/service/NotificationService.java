package com.jobguard.service;

import com.jobguard.dto.response.Responses.NotificationResponse;
import com.jobguard.entity.Notification;
import com.jobguard.entity.User;
import com.jobguard.exception.ResourceNotFoundException;
import com.jobguard.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional
public class NotificationService {
    private final NotificationRepository repo;
    private final CurrentUser current;

    public NotificationService(NotificationRepository repo, CurrentUser current) {
        this.repo = repo; this.current = current;
    }

    public void notify(User user, String message) {
        Notification n = new Notification();
        n.setUser(user);
        n.setMessage(message.length() > 500 ? message.substring(0, 500) : message);
        repo.save(n);
    }

    public List<NotificationResponse> mine() {
        return repo.findTop100ByUserIdOrderByCreatedAtDesc(current.get().getId()).stream()
                .map(n -> new NotificationResponse(n.getId(), n.getMessage(), n.isSeen(), n.getCreatedAt())).toList();
    }

    public Map<String, Long> unreadCount() {
        return Map.of("unread", repo.countByUserIdAndSeenFalse(current.get().getId()));
    }

    public void markRead(Long id) {
        Notification n = repo.findByIdAndUserId(id, current.get().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        n.setSeen(true);
    }

    public void markAllRead() {
        repo.findByUserIdAndSeenFalse(current.get().getId()).forEach(n -> n.setSeen(true));
    }
}
