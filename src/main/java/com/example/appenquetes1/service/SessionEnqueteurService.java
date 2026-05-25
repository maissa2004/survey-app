// com.example.appenquetes1.service.SessionEnqueteurService.java
package com.example.appenquetes1.service;

import com.example.appenquetes1.dto.session.SessionEnqueteurRequestDTO;
import com.example.appenquetes1.dto.session.SessionEnqueteurResponseDTO;
import com.example.appenquetes1.entity.*;
import com.example.appenquetes1.mapper.SessionEnqueteurMapper;
import com.example.appenquetes1.repository.NotificationRepository;
import com.example.appenquetes1.repository.SessionEnqueteurRepository;
import com.example.appenquetes1.repository.SessionSurveyRepository;
import com.example.appenquetes1.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SessionEnqueteurService {

    @Autowired
    private SessionEnqueteurRepository sessionEnqueteurRepository;

    @Autowired
    private SessionSurveyRepository sessionSurveyRepository;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private NotificationRepository notificationRepository;

    public List<SessionEnqueteurResponseDTO> getEnqueteursBySessionSurvey(Integer sessionSurveyId) {
        return sessionEnqueteurRepository.findByIdSessionSurvey(sessionSurveyId).stream()
                .map(SessionEnqueteurMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<SessionEnqueteurResponseDTO> getEnqueteursBySession(Integer sessionId) {
        List<Integer> sessionSurveyIds = sessionSurveyRepository.findByIdSession(sessionId).stream()
                .map(SessionSurvey::getId)
                .collect(Collectors.toList());

        return sessionEnqueteurRepository.findByIdSessionSurveyIn(sessionSurveyIds).stream()
                .map(SessionEnqueteurMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<User> getAvailableEnqueteursForSessionSurvey(Integer sessionSurveyId) {
        List<Integer> assignedUserIds = sessionEnqueteurRepository.findByIdSessionSurvey(sessionSurveyId).stream()
                .map(SessionEnqueteur::getIdUser)
                .collect(Collectors.toList());

        if (assignedUserIds.isEmpty()) {
            return userRepository.findByRole(User.Role.enqueteur);
        } else {
            return userRepository.findByRoleAndIdNotIn(User.Role.enqueteur, assignedUserIds);
        }
    }

    @Transactional
    public SessionEnqueteurResponseDTO assignEnqueteur(SessionEnqueteurRequestDTO request) {
        // Verif if  session_survey existe
        SessionSurvey sessionSurvey = sessionSurveyRepository.findById(request.getIdSessionSurvey()).orElse(null);
        if (sessionSurvey == null) {
            throw new RuntimeException("SessionSurvey non trouvé");
        }

        // Verif if user existe et c'est un enqueteur
        User user = userRepository.findById(request.getIdUser()).orElse(null);
        if (user == null) {
            throw new RuntimeException("Utilisateur non trouvé");
        }
        if (user.getRole() != User.Role.enqueteur) {
            throw new RuntimeException("L'utilisateur doit avoir le rôle enquêteur");
        }

        // Verif if déjà affecté
        if (sessionEnqueteurRepository.existsByIdSessionSurveyAndIdUser(request.getIdSessionSurvey(), request.getIdUser())) {
            throw new RuntimeException("Cet enquêteur est déjà affecté à ce survey");
        }

        SessionEnqueteur entity = SessionEnqueteurMapper.toEntity(request);
        SessionEnqueteur saved = sessionEnqueteurRepository.save(entity);

        // Charger les relations pour le DTO
        saved.setSessionSurvey(sessionSurvey);
        saved.setUser(user);

        // NOTIF POUR L'ENQUETEUR
        Survey survey = sessionSurvey.getSurvey();
        Session session = sessionSurvey.getSession();
// heure de notif/ affectation (formatter)
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm");
        String dateHeureNotif = now.format(formatter);
        Notification notif = new Notification();
        notif.setTitle("Nouvelle affectation");

        notif.setMessage("Vous avez été affecté(e) à l'enquête \"" + survey.getLibelle() +
                "\" dans le cadre de la session \"" + session.getIntitule() + "\" le " + dateHeureNotif + ".");
        notif.setType("AFFECTATION");
        notif.setReferenceId(sessionSurvey.getId());          // id_session_survey
        notif.setSurveyLibelle(survey.getLibelle());
        notif.setEnqueteurNom(user.getUsername());
        notif.setCreatedAt(now);
        notif.setRead(false);
        notificationRepository.save(notif);

        return SessionEnqueteurMapper.toDTO(saved);
    }

    @Transactional
    public void removeEnqueteur(Integer sessionSurveyId, Integer userId) {
        if (!sessionEnqueteurRepository.existsByIdSessionSurveyAndIdUser(sessionSurveyId, userId)) {
            throw new RuntimeException("Affectation non trouvée");
        }
        String username = userRepository.findById(userId).get().getUsername();
        notificationRepository.deleteByEnqueteurNomAndReferenceId(username, sessionSurveyId);
        sessionEnqueteurRepository.deleteByIdSessionSurveyAndIdUser(sessionSurveyId, userId);
    }
}