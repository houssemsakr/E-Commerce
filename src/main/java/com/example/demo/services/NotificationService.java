// Fichier: NotificationService.java
package com.example.demo.services;

import com.example.demo.models.*;
import com.example.demo.repositories.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final UserService userService; // À implémenter si pas existant

    /**
     * Créer une notification et l'envoyer via WebSocket
     */
    @Transactional
    public Notification createAndSendNotification(Long userId, String title, String message,
                                                  String type, String link) {
        _User user = userService.getUserById(userId); // Méthode à créer dans UserService

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setLink(link);
        notification.setStatus(NotificationStatus.UNREAD);

        Notification savedNotification = notificationRepository.save(notification);

        // Envoyer via WebSocket
        sendNotificationToUser(userId, savedNotification);

        return savedNotification;
    }

    /**
     * Notification pour un nouveau paiement
     */
    public void notifyPaymentSuccess(Long userId, Long orderId, Double amount) {
        String title = "Paiement confirmé";
        String message = String.format("Votre paiement de %.2f€ a été confirmé.", amount);
        String link = "/orders/" + orderId;

        createAndSendNotification(userId, title, message, "PAYMENT", link);
    }

    /**
     * Notification pour changement de statut de commande
     */
    public void notifyOrderStatusChange(Long userId, Long orderId, String newStatus) {
        String title = "Statut de commande mis à jour";
        String message = String.format("Votre commande #%d est maintenant '%s'.", orderId, newStatus);
        String link = "/orders/" + orderId;

        createAndSendNotification(userId, title, message, "ORDER", link);
    }

    /**
     * Notification pour nouveau commentaire sur un produit
     */
    public void notifyNewComment(Long userId, Long productId, String productName) {
        String title = "Nouveau commentaire";
        String message = String.format("Un nouveau commentaire a été ajouté sur '%s'.", productName);
        String link = "/products/" + productId;

        createAndSendNotification(userId, title, message, "COMMENT", link);
    }

    /**
     * Notification pour admin (ex: nouveau client inscrit)
     */
    public void notifyAdminNewClient(Long clientId, String clientName) {
        // Trouver tous les admins
        List<_User> admins = userService.getUsersByRole(_Role.ROLE_ADMIN); // Méthode à créer

        for (_User admin : admins) {
            String title = "Nouveau client inscrit";
            String message = String.format("%s vient de s'inscrire.", clientName);
            String link = "/admin/clients/" + clientId;

            createAndSendNotification(admin.getId_user(), title, message, "SYSTEM", link);
        }
    }

    /**
     * Envoyer une notification via WebSocket
     */
    private void sendNotificationToUser(Long userId, Notification notification) {
        String destination = "/user/" + userId + "/queue/notifications";
        messagingTemplate.convertAndSend(destination, notification);

        // Également envoyer à un topic général pour les mises à jour en temps réel
        messagingTemplate.convertAndSend("/topic/notifications", notification);
    }

    /**
     * Récupérer les notifications d'un utilisateur
     */
    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findByUserId(userId);
    }

    /**
     * Récupérer les notifications non lues
     */
    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationRepository.findByUserIdAndIsReadFalse(userId);
    }
    // Dans NotificationService.java - Ajoutez cette méthode
    public Notification getNotificationById(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification non trouvée avec l'ID : " + id));
    }
    /**
     * Marquer une notification comme lue
     */
    @Transactional
    public Notification markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification non trouvée"));

        notification.setRead(true);
        notification.setStatus(NotificationStatus.READ);

        return notificationRepository.save(notification);
    }

    /**
     * Marquer toutes les notifications comme lues
     */
    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsRead(userId);
    }

    /**
     * Obtenir le nombre de notifications non lues
     */
    public Long getUnreadCount(Long userId) {
        return notificationRepository.countUnreadByUserId(userId);
    }

    /**
     * Supprimer une notification
     */
    @Transactional
    public void deleteNotification(Long notificationId) {
        notificationRepository.deleteById(notificationId);
    }

    /**
     * Archiver les anciennes notifications
     */
    @Transactional
    public void archiveOldNotifications() {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        notificationRepository.archiveOldNotifications(thirtyDaysAgo);
    }
}