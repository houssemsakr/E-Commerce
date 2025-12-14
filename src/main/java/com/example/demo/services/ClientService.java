package com.example.demo.services;

import com.example.demo.models.Client;
import com.example.demo.models.Products;
import com.example.demo.models._Order;
import com.example.demo.repositories.ClientRepository;
import com.example.demo.repositories._OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@Service
public class ClientService {
    @Autowired
    StorageService storageService;
    @Autowired
    private ClientRepository clientRepository;
   @Autowired
    private _OrderRepository orderRepository;
    // CREATE - Créer un nouveau client
    public Client createClient(Client client, MultipartFile imageFile) {

        if (client.getName() == null || client.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire");
        }
        if (client.getFullname() == null || client.getFullname().trim().isEmpty()) {
            throw new IllegalArgumentException("Le prénom du client est obligatoire");
        }

        // 📌 Stocker l'image
        if (imageFile != null && !imageFile.isEmpty()) {
            String fileName = storageService.store(imageFile);
            client.setImage(fileName);
        }

        return clientRepository.save(client);
    }


    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }


    public Client getClientById(Long id) {
        return clientRepository.findById(id)
         .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'ID : " + id));
    }



    public Client updateClient(Long id, Client client , MultipartFile imageFile) {
        Client existingClient = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client non trouvé avec l'ID : " + id));
        String imageName = storageService.store(imageFile);
        existingClient.setImage(imageName);
        existingClient.setName(client.getName());
        existingClient.setFullname(client.getFullname());

        return clientRepository.save(existingClient );
    }


    public void deleteClient(Long id) {

        clientRepository.deleteById(id);
    }


}