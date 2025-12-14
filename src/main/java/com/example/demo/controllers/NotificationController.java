// Fichier: NotificationController.java (Version avec userId direct)
package com.example.demo.controllers;

import com.example.demo.models.Notification;
import com.example.demo.services.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * Endpoint REST pour récupérer les notifications
     */
    @GetMapping
    public ResponseEntity<List<Notification>> getUserNotifications(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal) {
        Long userId = getUserIdFromPrincipal(principal);
        List<Notification> notifications = notificationService.getUserNotifications(userId);
        return ResponseEntity.ok(notifications);
    }

    /**
     * Endpoint REST pour notifications non lues
     */
    @GetMapping("/unread")
    public ResponseEntity<List<Notification>> getUnreadNotifications(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal) {
        Long userId = getUserIdFromPrincipal(principal);
        List<Notification> notifications = notificationService.getUnreadNotifications(userId);
        return ResponseEntity.ok(notifications);
    }

    /**
     * Endpoint REST pour compter les notifications non lues
     */
    @GetMapping("/unread/count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal) {
        Long userId = getUserIdFromPrincipal(principal);
        Long count = notificationService.getUnreadCount(userId);
        return ResponseEntity.ok(Map.of("count", count));
    }

    /**
     * Endpoint REST pour marquer comme lue
     */
    @PutMapping("/{id}/read")
    public ResponseEntity<Notification> markAsRead(
            @PathVariable Long id,
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal) {
        Long userId = getUserIdFromPrincipal(principal);

        // Récupérer la notification
        Notification notification = notificationService.getNotificationById(id); // À ajouter dans service

        // Vérifier que la notification appartient à l'utilisateur
        if (notification.getUserId() != userId) { // Utilisez getUserId() au lieu de getUser().getId_user()
            return ResponseEntity.status(403).build();
        }

        Notification updated = notificationService.markAsRead(id);
        return ResponseEntity.ok(updated);
    }

    /**
     * Endpoint REST pour marquer toutes comme lues
     */
    @PutMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal) {
        Long userId = getUserIdFromPrincipal(principal);
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok().build();
    }

    /**
     * Supprimer une notification
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(
            @PathVariable Long id,
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal) {
        Long userId = getUserIdFromPrincipal(principal);
        Notification notification = notificationService.getNotificationById(id);

        if (notification.getUserId() != userId) {
            return ResponseEntity.status(403).build();
        }

        notificationService.deleteNotification(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Endpoint WebSocket pour envoyer une notification
     */
    @MessageMapping("/send-notification")
    @SendTo("/topic/notifications")
    public Notification sendNotification(Notification notification) {
        return notification;
    }

    /**
     * Endpoint WebSocket pour notifications privées
     */
    @MessageMapping("/private-notification")
    @SendToUser("/queue/notifications")
    public Notification sendPrivateNotification(Notification notification) {
        return notification;
    }

    /**
     * Helper pour extraire l'ID utilisateur du principal
     */
    private Long getUserIdFromPrincipal(org.springframework.security.core.userdetails.User principal) {
        if (principal == null) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        // Pour le développement, retournez un ID fixe
        // En production, implémentez la logique réelle
        return 1L; // À adapter avec votre logique d'authentification
    }
}