package com.example.demo.services;

import com.example.demo.models.Client;
import com.example.demo.models._Order;
import com.example.demo.models.Products;
import com.example.demo.repositories.ClientRepository;
import com.example.demo.repositories.ProductsRepository;
import com.example.demo.repositories._OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class _OrderService {

    @Autowired
    private _OrderRepository orderRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private ProductsRepository productsRepository;

    @Autowired
    private NotificationService notificationService;

    // CREATE
    @Transactional
    public _Order createOrder(_Order order) {
        if (order.getCity() == null || order.getCity().trim().isEmpty()) {
            throw new IllegalArgumentException("La ville est obligatoire");
        }

        _Order savedOrder = orderRepository.save(order);

        // Envoyer notification de création de commande
        if (savedOrder.getClient() != null) {
            notificationService.notifyOrderStatusChange(
                    savedOrder.getClient().getId(),
                    savedOrder.getId(),
                    "created"
            );
        }

        return savedOrder;
    }

    // READ - Toutes les commandes
    public List<_Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Obtenir une commande par ID
    public _Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée avec l'ID : " + id));
    }

    // UPDATE - Mise à jour standard
    @Transactional
    public _Order updateOrder(Long id, _Order orderDetails) {
        _Order existingOrder = getOrderById(id);

        // Mise à jour des champs
        if (orderDetails.getCity() != null) {
            existingOrder.setCity(orderDetails.getCity());
        }
        if (orderDetails.getNeighberhood() != null) {
            existingOrder.setNeighberhood(orderDetails.getNeighberhood());
        }
        if (orderDetails.getPost() != null) {
            existingOrder.setPost(orderDetails.getPost());
        }

        return orderRepository.save(existingOrder);
    }

    // UPDATE - Changer le statut de la commande avec notification
    @Transactional
    public _Order updateOrderStatus(Long id, String newStatus) {
        _Order order = getOrderById(id);

        // Sauvegarder l'ancien statut pour vérifier le changement
        String oldStatus = order.getStatus();
        order.setStatus(newStatus);

        _Order updatedOrder = orderRepository.save(order);

        // Envoyer notification seulement si le statut a changé
        if (!oldStatus.equals(newStatus) && order.getClient() != null) {
            notificationService.notifyOrderStatusChange(
                    order.getClient().getId(),
                    order.getId(),
                    newStatus
            );
        }

        return updatedOrder;
    }

    // DELETE
    @Transactional
    public void deleteOrder(Long id) {
        _Order order = getOrderById(id);

        // Envoyer notification de suppression
        if (order.getClient() != null) {
            notificationService.notifyOrderStatusChange(
                    order.getClient().getId(),
                    order.getId(),
                    "deleted"
            );
        }

        orderRepository.delete(order);
    }

    // AJOUTER commande avec client et produit
    @Transactional
    public _Order ajouterOrder(Long idClient, Long idProduct, _Order order) {
        Client client = clientRepository.findById(idClient)
                .orElseThrow(() -> new RuntimeException("Client non trouvé avec l'ID : " + idClient));

        Products product = productsRepository.findById(idProduct)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'ID : " + idProduct));

        order.setClient(client);
        order.setProducts(product);
        order.setStatus("en_attente"); // Statut par défaut

        _Order savedOrder = orderRepository.save(order);

        // Envoyer notification de création
        notificationService.notifyOrderStatusChange(
                client.getId(),
                savedOrder.getId(),
                "created"
        );

        return savedOrder;
    }

    // Méthode pour obtenir les commandes d'un client
    public List<_Order> getOrdersByClient(Long clientId) {
        // Cette méthode nécessite une requête custom dans le repository
        // Pour l'instant, on filtre manuellement
        return orderRepository.findAll().stream()
                .filter(order -> order.getClient() != null && order.getClient().getId().equals(clientId))
                .toList();
    }

    // Méthode pour obtenir les commandes par statut
    public List<_Order> getOrdersByStatus(String status) {
        return orderRepository.findAll().stream()
                .filter(order -> status.equals(order.getStatus()))
                .toList();
    }
}