package com.example.demo.services;

import com.example.demo.models.Client;
import com.example.demo.models.Commentaire;
import com.example.demo.models.Products;
import com.example.demo.repositories.ClientRepository;
import com.example.demo.repositories.CommentaireRepository;
import com.example.demo.repositories.ProductsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentaireService {

    @Autowired
    private CommentaireRepository commentaireRepository;
    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private ProductsRepository productsRepository;
    @Autowired
    private NotificationService notificationService;

    // Ajouter un commentaire par client et produit
    public Commentaire addCommentaire(Long idClient, Long idProduct, Commentaire commentaire) {
        Client client = clientRepository.findById(idClient)
                .orElseThrow(() -> new RuntimeException("Client non trouvé"));

        Products product = productsRepository.findById(idProduct)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé"));

        commentaire.setClient(client);
        commentaire.setProduct(product);

        // Après création du commentaire
        notificationService.notifyNewComment(
                idClient, // Ou l'ID du propriétaire du produit
                idProduct,
                product.getName()
        );
        return commentaireRepository.save(commentaire);
    }

    // Récupérer tous les commentaires d'un client
    public List<Commentaire> getCommentairesByClient(Long idClient) {
        return commentaireRepository.findByClientId(idClient);
    }

    // Récupérer tous les commentaires d'un produit
    public List<Commentaire> getCommentairesByProduct(Long idProduct) {
        return commentaireRepository.findByProductId(idProduct);
    }
}
