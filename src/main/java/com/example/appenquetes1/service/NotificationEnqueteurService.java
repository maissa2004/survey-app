package com.example.appenquetes1.service;

import com.example.appenquetes1.dto.notification.NotificationEnqueteurDTO;
import com.example.appenquetes1.entity.Notification;
import com.example.appenquetes1.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationEnqueteurService {

    @Autowired
    private NotificationRepository notificationRepository;

    public List<NotificationEnqueteurDTO> getAffectationsForEnqueteur(String username) {
        List<Notification> list = notificationRepository.findByEnqueteurNomAndType(username, "AFFECTATION",
                Sort.by(Sort.Direction.DESC, "createdAt"));
        return list.stream().map(this::toDTO).collect(Collectors.toList());
    }

    public long getUnreadCount(String username) {
        return notificationRepository.countByEnqueteurNomAndIsReadFalseAndType(username, "AFFECTATION");
    }

    @Transactional
    public void markAsRead(Long notificationId, String username) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification non trouvée"));
        if (!n.getEnqueteurNom().equals(username)) {
            throw new RuntimeException("Non autorisé");
        }
        n.setRead(true);
        notificationRepository.save(n);
    }

    @Transactional
    public void markAllAsRead(String username) {
        List<Notification> unread = notificationRepository.findByEnqueteurNomAndIsReadFalse(username);
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
    }

    @Transactional
    public void deleteNotification(Long notificationId, String username) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification non trouvée"));
        if (!n.getEnqueteurNom().equals(username)) {
            throw new RuntimeException("Non autorisé");
        }
        notificationRepository.delete(n);
    }

    @Transactional
    public void deleteAllNotifications(String username) {
        notificationRepository.deleteByEnqueteurNom(username);
    }

    private NotificationEnqueteurDTO toDTO(Notification n) {
        return new NotificationEnqueteurDTO(
                n.getId(), n.getTitle(), n.getMessage(), n.getType(),
                n.getReferenceId(), n.getSurveyLibelle(), n.getCreatedAt(), n.isRead()
        );
    }
}