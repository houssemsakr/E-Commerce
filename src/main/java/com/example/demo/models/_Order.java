package com.example.demo.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class _Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String city;
    private String neighberhood;
    private String post;
    private String status = "en_attente"; // en_attente, payée, expédiée, livrée, annulée, remboursée
    @ManyToOne
    private Client client;
    @ManyToOne
    private Products products;
}
