package com.example.appenquetes1.controller;

import com.example.appenquetes1.entity.Notification;
import com.example.appenquetes1.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("hasAuthority('ADMIN')")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

//    @GetMapping
//    public ResponseEntity<List<Notification>> getAllNotifications() {
//        return ResponseEntity.ok(notificationService.getAllNotifications());
//    }


    @GetMapping("/unread")
    public ResponseEntity<List<Notification>> getUnreadNotifications() {
        return ResponseEntity.ok(notificationService.getUnreadNotifications());
    }

    @GetMapping
    public List<Notification> getNotifications(@RequestParam(required = false) String type) {
        return notificationService.getNotificationsByType(type);
    }

    @GetMapping("/unread/count")
    public Map<String, Long> getUnreadCount(@RequestParam(required = false) String type) {
        long count = notificationService.getUnreadCountByType(type);
        return Map.of("count", count);
    }
//    @GetMapping("/unread/count")
//    public ResponseEntity<Map<String, Long>> getUnreadCount() {
//        Map<String, Long> response = new HashMap<>();
//        response.put("count", notificationService.getUnreadCount());
//        return ResponseEntity.ok(response);
//    }

    @PutMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead() {
        notificationService.markAllAsRead();
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/clear-all")
    public ResponseEntity<Void> deleteAllNotifications() {
        notificationService.deleteAllNotifications();
        return ResponseEntity.ok().build();
    }
}