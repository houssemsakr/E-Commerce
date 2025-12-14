package com.example.demo.controllers;

import com.example.demo.models.Products;
import com.example.demo.models.Vendeur;
import com.example.demo.services.ProductService;
import com.example.demo.services.VendeurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/vendeur")
public class VendeurController {
    @Autowired
    private VendeurService vendeurService ;

    // CREATE
    @PostMapping(value = "/add", consumes = "multipart/form-data")
    public Vendeur addVendeur(
            @ModelAttribute Vendeur vendeur,
            @RequestParam("imageFile") MultipartFile imageFile
    ) {
        return vendeurService.addVendeur(vendeur, imageFile);
    }


    @GetMapping("/vendeurtList")
    public List<Vendeur> getAllVendeurs() {
        List<Vendeur> vendeurs = vendeurService.getAllVendeurs();

        vendeurs.forEach(v -> {
            if (v.getImage() != null) {
                String imageUrl = MvcUriComponentsBuilder
                        .fromMethodName(UploadController.class, "getFile", v.getImage())
                        .build().toString();
                v.setImage(imageUrl);
            }
        });

        return vendeurs;
    }

    // READ BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Vendeur> getVendeurById(@PathVariable Long id) {
        try {
            Vendeur vendeur = vendeurService.getVendeurById(id);

            if (vendeur.getImage() != null) {
                String imageUrl = MvcUriComponentsBuilder
                        .fromMethodName(UploadController.class, "getFile", vendeur.getImage())
                        .build().toString();

                vendeur.setImage(imageUrl);
            }

            return new ResponseEntity<>(vendeur, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }


    // UPDATE
    @PutMapping("/update/{id}")
    public Vendeur updateVendeur(
            @PathVariable Long id,
            @ModelAttribute Vendeur vendeur,
            @RequestParam("imageFile") MultipartFile imageFile
    ) {
        return vendeurService.updateVendeur(id, vendeur, imageFile);
    }


    // DELETE
    @DeleteMapping("/delete/{id}")
    void deleteVendeur(@PathVariable Long id) {
        vendeurService.deleteVendeur(id);
    }

}
