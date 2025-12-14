package com.example.demo.services;

import com.example.demo.models.Category;
import com.example.demo.repositories.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    // CREATE - Créer une nouvelle catégorie
    public Category createCategory(Category category) {
        // Validation basique
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de la catégorie ne peut pas être vide");
        }
        return categoryRepository.save(category);
    }

    // toutes les catégories
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // une catégorie par son ID
    public Category getCategoryById(Long id) {
        Optional<Category> category = categoryRepository.findById(id);
        if (category.isPresent()) {
            return category.get();
        } else {
            throw new RuntimeException("Catégorie non trouvée avec l'ID : " + id);
        }
    }

    // Mettre à jour une catégorie
    public Category updateCategory(Long id, Category categoryDetails) {
        // Vérifier si la catégorie existe
        Category existingCategory = getCategoryById(id);

        // Mettre à jour les champs
        existingCategory.setName(categoryDetails.getName());

        // Sauvegarder les modifications
        return categoryRepository.save(existingCategory);
    }

    // Supprimer une catégorie
    public void deleteCategory(Long id) {
        // Vérifier si la catégorie existe avant suppression
        Category category = getCategoryById(id);
        categoryRepository.delete(category);
    }

}