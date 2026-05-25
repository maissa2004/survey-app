package com.example.appenquetes1.controller;

import com.example.appenquetes1.entity.SessionSurvey;
import com.example.appenquetes1.repository.SessionEnqueteurRepository;
import com.example.appenquetes1.repository.SessionSurveyRepository;
import com.example.appenquetes1.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.http.HttpStatus;
@RestController
@RequestMapping("/api/session-survey")
public class SessionSurveyController {
    @Autowired
    private SessionSurveyRepository sessionSurveyRepository;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SessionEnqueteurRepository sessionEnqueteurRepository;

    @GetMapping("/{id}/surveyId")
    public ResponseEntity<Integer> getSurveyIdBySessionSurvey(
            @PathVariable Integer id,
            @AuthenticationPrincipal UserDetails userDetails) {

        SessionSurvey ss = sessionSurveyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("SessionSurvey non trouvé"));

        // Récupérer l'ID de l'utilisateur connecté
        Integer userId = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"))
                .getId();

        // Vérifier si l'enquêteur est toujours affecté
        boolean isAssigned = sessionEnqueteurRepository.existsByIdSessionSurveyAndIdUser(id, userId);
        if (!isAssigned) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(ss.getIdSurvey());
    }
}
