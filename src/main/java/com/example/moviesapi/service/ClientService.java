package com.example.moviesapi.service;

import com.example.moviesapi.model.Client;
import com.example.moviesapi.repository.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ClientService {
    
    private final ClientRepository clientRepository;
    
    @Autowired
    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }
    
    /**
     * Get all clients
     */
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }
    
    /**
     * Get a client by email
     */
    public Optional<Client> getClientByEmail(String email) {
        return clientRepository.findById(email);
    }
    
    /**
     * Create a new client
     */
    public Client createClient(Client client) {
        // Validate input data
        if (client.getEmail() == null || client.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (client.getFirstName() == null || client.getFirstName().trim().isEmpty()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (client.getLastName() == null || client.getLastName().trim().isEmpty()) {
            throw new IllegalArgumentException("Last name is required");
        }
        
        // Check if a client with the same email already exists
        if (clientRepository.existsById(client.getEmail())) {
            throw new IllegalArgumentException(
                "A client with email '" + client.getEmail() + "' already exists");
        }
        
        return clientRepository.save(client);
    }
}
