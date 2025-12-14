package com.example.demo.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private _User user;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client; // Alternative si notification pour client

    private String title;
    private String message;
    private String type; // ORDER, PAYMENT, PROMOTION, SYSTEM

    @Enumerated(EnumType.STRING)
    private NotificationStatus status;

    private boolean isRead = false;
    private LocalDateTime createdAt;
    private String link; // URL pour redirection (ex: /orders/123)

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = NotificationStatus.UNREAD;
        }
    }
    // Méthode pour récupérer l'ID utilisateur
    public Long getUserId() {
        if (user != null) {
            return user.getId_user();
        }
        return null;
    }

}