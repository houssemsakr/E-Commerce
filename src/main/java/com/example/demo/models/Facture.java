package com.example.demo.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "factures")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Facture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numeroFacture; // Format: FACT-2024-001
    private LocalDateTime dateFacturation;
    private LocalDateTime dateEcheance;

    @Enumerated(EnumType.STRING)
    private StatutFacture statut; // EN_ATTENTE, PAYEE, ANNULEE, RETARD

    private Double montantHT;
    private Double tauxTVA = 20.0; // TVA par défaut 20%
    private Double montantTVA;
    private Double montantTTC;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne
    @JoinColumn(name = "commande_id")
    private _Order commande;

    @ManyToOne
    @JoinColumn(name = "paiement_id")
    private Payment paiement;

    // Adresse de facturation
    private String adresseFacturation;
    private String villeFacturation;
    private String codePostalFacturation;
    private String paysFacturation = "France";

    @ElementCollection
    @CollectionTable(name = "facture_lignes", joinColumns = @JoinColumn(name = "facture_id"))
    private List<LigneFacture> lignes;

    private String notes; // Notes supplémentaires

    @PrePersist
    public void prePersist() {
        dateFacturation = LocalDateTime.now();
        if (dateEcheance == null) {
            dateEcheance = dateFacturation.plusDays(30); // Échéance à 30 jours
        }
        genererNumeroFacture();
        calculerMontants();
    }

    public void genererNumeroFacture() {
        if (this.numeroFacture == null) {
            String annee = String.valueOf(LocalDateTime.now().getYear());
            // Format: FACT-ANNEE-XXXX (on complétera avec l'ID)
            this.numeroFacture = "FACT-" + annee + "-" + String.format("%04d", this.id != null ? this.id : 0);
        }
    }

    public void calculerMontants() {
        if (lignes != null && !lignes.isEmpty()) {
            this.montantHT = lignes.stream()
                    .mapToDouble(LigneFacture::getMontantTotalHT)
                    .sum();
        }
        this.montantTVA = (montantHT * tauxTVA) / 100;
        this.montantTTC = montantHT + montantTVA;
    }
}