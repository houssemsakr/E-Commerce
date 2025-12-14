package com.example.demo.services;

import com.example.demo.models.Products;
import com.example.demo.models.Vendeur;
import com.example.demo.repositories.VendeurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@Service
public class VendeurService {

    @Autowired
    private VendeurRepository vendeurRepository;
    @Autowired
    StorageService storageService;

    public Vendeur addVendeur(Vendeur vendeur, MultipartFile imageFile) {

        String imageName = storageService.store(imageFile);
        vendeur.setImage(imageName);

        return vendeurRepository.save(vendeur);
    }



    // UPDATE - Mettre à jour un vendeur
    public Vendeur updateVendeur(Long id, Vendeur vendeurDetails, MultipartFile imageFile) {

        Vendeur existingVendeur = getVendeurById(id);

        if (imageFile != null && !imageFile.isEmpty()) {
            String imageName = storageService.store(imageFile);
            existingVendeur.setImage(imageName);
        }

        existingVendeur.setName(vendeurDetails.getName());
        existingVendeur.setPrenom(vendeurDetails.getPrenom());

        return vendeurRepository.save(existingVendeur);
    }



    public List<Vendeur> getAllVendeurs() {
        return vendeurRepository.findAll();
    }


    public Vendeur getVendeurById(Long id) {
        return vendeurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'ID : " + id));
    }


    public void deleteVendeur(Long id) {
        vendeurRepository.deleteById(id);
    }

}