package com.example.demo.services;

import com.example.demo.models.Category;
import com.example.demo.models.Products;
import com.example.demo.models.Vendeur;
import com.example.demo.repositories.CategoryRepository;
import com.example.demo.repositories.ProductsRepository;
import com.example.demo.repositories.VendeurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class ProductService {
    @Autowired
    StorageService storageService;
    @Autowired
    private ProductsRepository productsRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private VendeurRepository VendeurRepository;
    public Products addProduct(Products products){
        return productsRepository.save(products);
    }
    public Products updateProduct(Long id, Products productDetails) {
        // 1. Vérifier si le produit existe
        Products existingProduct = getProductById(id);

        // 2. Mettre à jour tous les champs
        existingProduct.setName(productDetails.getName());
        existingProduct.setDescription(productDetails.getDescription());
        existingProduct.setPrice(productDetails.getPrice());
        existingProduct.setInStock(productDetails.getInStock());

        // 3. Sauvegarder les modifications
        return productsRepository.save(existingProduct);
    }
    public List<Products> getAllProducts(){
        return productsRepository.findAll();
    }
    public Products getProductById(Long id) {
        return productsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'ID : " + id));
    }
    public void deleteProduct(Long id){
        productsRepository.deleteById(id);
    }

    public Products saveProductByCategory(Long idcategory, Long idVendeur, Products products, MultipartFile imageFile)
    {
        Category category = categoryRepository.findById(idcategory).get();
        Vendeur vendeur = VendeurRepository.findById(idVendeur).get();

        // stocker l'image dans upload-dir
          String p = storageService.store(imageFile);

            // enregistrer le nom de l'image dans le produit
            products.setImage(p);

        products.setCategory(category);
        products.setName(products.getName());
        products.setDescription(products.getDescription());
        products.setPrice(products.getPrice());
        products.setVendeur(vendeur);
        return productsRepository.save(products);
    }
    public List<Products> getProductsByVendeur(Long vendeurId) {
        return productsRepository.findByVendeurId(vendeurId);
    }

    public List<Products> getProductsByName(String name) {
        return productsRepository.findProductsByName(name);
    }


}
