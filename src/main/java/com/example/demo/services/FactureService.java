package com.example.demo.services;

import com.example.demo.models.*;
import com.example.demo.repositories.ClientRepository;
import com.example.demo.repositories.FactureRepository;
import com.example.demo.repositories.PaymentRepository;
import com.example.demo.repositories._OrderRepository;
import com.example.demo.request.FactureRequest;
import com.example.demo.request.LigneFactureRequest;
import com.example.demo.utils.PDFGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FactureService {

    private final FactureRepository factureRepository;
    private final PDFGeneratorService pdfGeneratorService;
    private final _OrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final PaymentRepository paymentRepository;


    @Transactional
    public Facture creerFacture(FactureRequest request) {
        // Récupérer les entités associées
        _Order commande = orderRepository.findById(request.getCommandeId())
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));

        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new RuntimeException("Client non trouvé"));

        Payment paiement = request.getPaiementId() != null ?
                paymentRepository.findById(request.getPaiementId())
                        .orElse(null) : null;

        // Créer la facture
        Facture facture = new Facture();
        facture.setClient(client);
        facture.setCommande(commande);
        facture.setPaiement(paiement);

        // Copier l'adresse de facturation
        facture.setAdresseFacturation(request.getAdresseFacturation());
        facture.setVilleFacturation(request.getVilleFacturation());
        facture.setCodePostalFacturation(request.getCodePostalFacturation());
        facture.setPaysFacturation(request.getPaysFacturation());

        // Définir le statut
        facture.setStatut(StatutFacture.EN_ATTENTE);

        // Convertir LigneFactureRequest → LigneFacture
        List<LigneFacture> lignes = request.getLignes().stream()
                .map(this::convertToLigneFacture)
                .collect(Collectors.toList());

        facture.setLignes(lignes);

        // Calculer les montants
        facture.calculerMontants();

        // Générer le numéro de facture
        facture.genererNumeroFacture();

        return factureRepository.save(facture);
    }

    // Méthode de conversion
    private LigneFacture convertToLigneFacture(LigneFactureRequest request) {
        return new LigneFacture(
                request.getDescription(),
                request.getQuantite(),
                request.getPrixUnitaireHT(),
                request.getTauxTVA(),
                request.getUnite()
        );
    }

    @Transactional
    public Facture genererFactureDepuisCommande(Long commandeId, Long paiementId) {
        _Order commande = orderRepository.findById(commandeId)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));

        Payment paiement = paiementId != null ?
                paymentRepository.findById(paiementId)
                        .orElseThrow(() -> new RuntimeException("Paiement non trouvé")) : null;

        // Vérifier si une facture existe déjà
        List<Facture> facturesExistantes = factureRepository.findByCommandeId(commandeId);
        if (!facturesExistantes.isEmpty()) {
            throw new RuntimeException("Une facture existe déjà pour cette commande");
        }

        // Créer les lignes de facture à partir des produits
        List<LigneFacture> lignes = List.of(
                new LigneFacture(
                        commande.getProducts().getName(),
                        1, // quantité
                        commande.getProducts().getPrice(),
                        20.0, // TVA 20%
                        "pièce"
                )
        );

        // Créer la facture
        Facture facture = new Facture();
        facture.setClient(commande.getClient());
        facture.setCommande(commande);
        facture.setPaiement(paiement);
        facture.setLignes(lignes);
        facture.setStatut(paiement != null && "succeeded".equals(paiement.getStatus())
                ? StatutFacture.PAYEE
                : StatutFacture.EN_ATTENTE);

        // Récupérer l'adresse de livraison comme adresse de facturation
        facture.setAdresseFacturation(commande.getNeighberhood());
        facture.setVilleFacturation(commande.getCity());
        facture.setCodePostalFacturation(commande.getPost());

        facture.calculerMontants();

        return factureRepository.save(facture);
    }

    public byte[] genererPDFFacture(Long factureId) {
        Facture facture = getFactureById(factureId);
        return pdfGeneratorService.genererFacturePDF(facture);
    }

    public Facture getFactureById(Long id) {
        return factureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée avec l'ID : " + id));
    }

    public Facture getFactureByNumero(String numeroFacture) {
        return factureRepository.findByNumeroFacture(numeroFacture)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée avec le numéro : " + numeroFacture));
    }

    public List<Facture> getFacturesByClient(Long clientId) {
        return factureRepository.findByClientId(clientId);
    }

    public List<Facture> getFacturesByStatut(StatutFacture statut) {
        return factureRepository.findByStatut(statut);
    }

    public List<Facture> getFacturesEnRetard() {
        LocalDateTime maintenant = LocalDateTime.now();
        return factureRepository.findByDateEcheanceBeforeAndStatutNot(maintenant, StatutFacture.PAYEE);
    }

    @Transactional
    public Facture mettreAJourStatut(Long factureId, StatutFacture nouveauStatut) {
        Facture facture = getFactureById(factureId);
        facture.setStatut(nouveauStatut);
        return factureRepository.save(facture);
    }

    @Transactional
    public void supprimerFacture(Long id) {
        Facture facture = getFactureById(id);
        if (facture.getStatut() == StatutFacture.PAYEE) {
            throw new RuntimeException("Impossible de supprimer une facture déjà payée");
        }
        factureRepository.delete(facture);
    }

    public Double getChiffreAffairesMensuel(int annee, int mois) {
        LocalDateTime debut = LocalDateTime.of(annee, mois, 1, 0, 0);
        LocalDateTime fin = debut.plusMonths(1);
        return factureRepository.getChiffreAffairesPeriode(debut, fin);
    }
}