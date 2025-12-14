package com.example.demo.models;
import jakarta.persistence.*;
import lombok.*;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Products {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    private Double price;
    private Boolean inStock;
    private String image;
    @ManyToOne
    private Category category;
    @ManyToOne
    private Vendeur vendeur;
}
