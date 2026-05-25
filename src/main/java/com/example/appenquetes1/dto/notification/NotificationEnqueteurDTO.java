package com.example.appenquetes1.dto.notification;

import java.time.LocalDateTime;

public class NotificationEnqueteurDTO {
    private Long id;
    private String title;
    private String message;
    private String type;
    private Integer referenceId;
    private String surveyLibelle;
    private LocalDateTime createdAt;
    private boolean read;

    public NotificationEnqueteurDTO() {}

    public NotificationEnqueteurDTO(Long id, String title, String message, String type,
                                    Integer referenceId, String surveyLibelle,
                                    LocalDateTime createdAt, boolean read) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.type = type;
        this.referenceId = referenceId;
        this.surveyLibelle = surveyLibelle;
        this.createdAt = createdAt;
        this.read = read;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Integer getReferenceId() { return referenceId; }
    public void setReferenceId(Integer referenceId) { this.referenceId = referenceId; }

    public String getSurveyLibelle() { return surveyLibelle; }
    public void setSurveyLibelle(String surveyLibelle) { this.surveyLibelle = surveyLibelle; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
}