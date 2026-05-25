package com.example.appenquetes1.controller;

import com.example.appenquetes1.dto.notification.NotificationEnqueteurDTO;
import com.example.appenquetes1.service.NotificationEnqueteurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/enqueteur/notifications")
public class NotificationEnqueteurController {

    @Autowired
    private NotificationEnqueteurService service;

    @GetMapping
    public ResponseEntity<List<NotificationEnqueteurDTO>> getMyNotifications(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(service.getAffectationsForEnqueteur(user.getUsername()));
    }

    @GetMapping("/unread/count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(
            @AuthenticationPrincipal UserDetails user) {
        long count = service.getUnreadCount(user.getUsername());
        Map<String, Long> res = new HashMap<>();
        res.put("count", count);
        return ResponseEntity.ok(res);
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id,
                                           @AuthenticationPrincipal UserDetails user) {
        service.markAsRead(id, user.getUsername());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(@AuthenticationPrincipal UserDetails user) {
        service.markAllAsRead(user.getUsername());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(@PathVariable Long id,
                                                   @AuthenticationPrincipal UserDetails user) {
        service.deleteNotification(id, user.getUsername());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/clear-all")
    public ResponseEntity<Void> deleteAllNotifications(@AuthenticationPrincipal UserDetails user) {
        service.deleteAllNotifications(user.getUsername());
        return ResponseEntity.ok().build();
    }
}