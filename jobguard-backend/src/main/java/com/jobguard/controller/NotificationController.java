package com.jobguard.controller;

import com.jobguard.dto.response.Responses.MessageResponse;
import com.jobguard.dto.response.Responses.NotificationResponse;
import com.jobguard.service.NotificationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Any authenticated user (candidate or recruiter) reads only their own notifications. */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService service;

    public NotificationController(NotificationService service) { this.service = service; }

    @GetMapping
    public List<NotificationResponse> list() { return service.mine(); }

    @GetMapping("/unread-count")
    public Map<String, Long> unread() { return service.unreadCount(); }

    @PutMapping("/{id}/read")
    public MessageResponse read(@PathVariable Long id) { service.markRead(id); return new MessageResponse("OK"); }

    @PutMapping("/read-all")
    public MessageResponse readAll() { service.markAllRead(); return new MessageResponse("OK"); }
}
