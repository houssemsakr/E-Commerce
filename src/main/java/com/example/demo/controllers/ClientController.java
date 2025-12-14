package com.example.demo.controllers;

import com.example.demo.models.Client;
import com.example.demo.models.Products;
import com.example.demo.models.Vendeur;
import com.example.demo.services.ClientService;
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
@RequestMapping("/client")
public class ClientController {
    @Autowired
    private ClientService clientService ;

    // CREATE
    @PostMapping(value = "/add", consumes = "multipart/form-data")
    public Client createClient(
            @ModelAttribute Client client,
            @RequestPart("imageFile") MultipartFile imageFile
    ) {
        return clientService.createClient(client, imageFile);
    }
    // READ ALL
    @GetMapping("/clienttList")
    public List<Client> getAllClients() {
        List<Client> clients = clientService.getAllClients();

        clients.forEach(c -> {
            if (c.getImage() != null) {
                String imageUrl = MvcUriComponentsBuilder
                        .fromMethodName(UploadController.class, "getFile", c.getImage())
                        .build().toString();
                c.setImage(imageUrl);
            }
        });

        return clients;
    }

    // READ BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Client> getClientById(@PathVariable Long id) {
        try {
            Client client = clientService.getClientById(id);

            // Ajouter l’URL générée
            String imageUrl = MvcUriComponentsBuilder
                    .fromMethodName(UploadController.class, "getFile", client.getImage())
                    .build().toString();

            client.setImage(imageUrl);

            return new ResponseEntity<>(client, HttpStatus.OK);

        } catch (RuntimeException e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }


    // UPDATE
    @PutMapping("/update/{id}")
    public Client updateClient(@PathVariable Long id, @ModelAttribute Client client,@RequestPart MultipartFile imageFile) {
        return clientService.updateClient(id, client,imageFile);
    }

    // DELETE
    @DeleteMapping("/delete/{id}")
    void deleteClient(@PathVariable Long id) {
        clientService.deleteClient(id);
    }

}

