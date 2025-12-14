package com.example.demo.repositories;

import com.example.demo.models.Products;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;


public interface ProductsRepository extends JpaRepository<Products, Long> {
    List<Products> findByVendeurId(Long vendeurId);

    List<Products> findProductsByName(String name);
}
