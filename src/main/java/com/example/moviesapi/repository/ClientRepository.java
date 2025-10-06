package com.example.moviesapi.repository;

import com.example.moviesapi.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClientRepository extends JpaRepository<Client, String> {
    // Inherits save() and findAll() methods from JpaRepository
    // save() for creating/updating clients
    // findAll() for listing all clients
}
