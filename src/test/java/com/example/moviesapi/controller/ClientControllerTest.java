package com.example.moviesapi.controller;

import com.example.moviesapi.model.Client;
import com.example.moviesapi.service.ClientService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClientController.class)
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClientService clientService;

    @Autowired
    private ObjectMapper objectMapper;

    private Client testClient;

    @BeforeEach
    void setUp() {
        testClient = new Client();
        testClient.setEmail("test@example.com");
        testClient.setFirstName("John");
        testClient.setLastName("Doe");
        testClient.setCreatedAt(LocalDateTime.now());
        testClient.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void getAllClients_ShouldReturnListOfClients() throws Exception {
        // Arrange
        Client client1 = new Client("client1@example.com", "Alice", "Smith");
        Client client2 = new Client("client2@example.com", "Bob", "Johnson");
        List<Client> clients = Arrays.asList(client1, client2);

        when(clientService.getAllClients()).thenReturn(clients);

        // Act & Assert
        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].email").value("client1@example.com"))
                .andExpect(jsonPath("$[0].firstName").value("Alice"))
                .andExpect(jsonPath("$[0].lastName").value("Smith"))
                .andExpect(jsonPath("$[1].email").value("client2@example.com"))
                .andExpect(jsonPath("$[1].firstName").value("Bob"))
                .andExpect(jsonPath("$[1].lastName").value("Johnson"));

        verify(clientService, times(1)).getAllClients();
    }

    @Test
    void getAllClients_WhenNoClientsExist_ShouldReturnEmptyArray() throws Exception {
        // Arrange
        when(clientService.getAllClients()).thenReturn(Arrays.asList());

        // Act & Assert
        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(clientService, times(1)).getAllClients();
    }

    @Test
    void getClientByEmail_WhenClientExists_ShouldReturnClient() throws Exception {
        // Arrange
        String email = "test@example.com";
        when(clientService.getClientByEmail(email)).thenReturn(Optional.of(testClient));

        // Act & Assert
        mockMvc.perform(get("/api/clients/{email}", email))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"));

        verify(clientService, times(1)).getClientByEmail(email);
    }

    @Test
    void getClientByEmail_WhenClientDoesNotExist_ShouldReturnNotFound() throws Exception {
        // Arrange
        String email = "nonexistent@example.com";
        when(clientService.getClientByEmail(email)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/clients/{email}", email))
                .andExpect(status().isNotFound());

        verify(clientService, times(1)).getClientByEmail(email);
    }

    @Test
    void createClient_WithValidData_ShouldReturnCreatedClient() throws Exception {
        // Arrange
        Client newClient = new Client("new@example.com", "Jane", "Smith");
        when(clientService.createClient(any(Client.class))).thenReturn(newClient);

        String clientJson = objectMapper.writeValueAsString(newClient);

        // Act & Assert
        mockMvc.perform(post("/api/clients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(clientJson))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.email").value("new@example.com"))
                .andExpect(jsonPath("$.firstName").value("Jane"))
                .andExpect(jsonPath("$.lastName").value("Smith"));

        verify(clientService, times(1)).createClient(any(Client.class));
    }

    @Test
    void createClient_WithDuplicateEmail_ShouldReturnBadRequest() throws Exception {
        // Arrange
        when(clientService.createClient(any(Client.class)))
                .thenThrow(new IllegalArgumentException("A client with email 'test@example.com' already exists"));

        String clientJson = objectMapper.writeValueAsString(testClient);

        // Act & Assert
        mockMvc.perform(post("/api/clients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(clientJson))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("A client with email 'test@example.com' already exists"));

        verify(clientService, times(1)).createClient(any(Client.class));
    }

    @Test
    void createClient_WithInvalidEmail_ShouldReturnBadRequest() throws Exception {
        // Arrange
        Client invalidClient = new Client("invalid-email", "John", "Doe");
        String clientJson = objectMapper.writeValueAsString(invalidClient);

        // Act & Assert
        mockMvc.perform(post("/api/clients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(clientJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createClient_WithMissingFirstName_ShouldReturnBadRequest() throws Exception {
        // Arrange
        Client clientWithoutFirstName = new Client();
        clientWithoutFirstName.setEmail("test@example.com");
        clientWithoutFirstName.setFirstName("");
        clientWithoutFirstName.setLastName("Doe");

        String clientJson = objectMapper.writeValueAsString(clientWithoutFirstName);

        // Act & Assert
        mockMvc.perform(post("/api/clients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(clientJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createClient_WithMissingLastName_ShouldReturnBadRequest() throws Exception {
        // Arrange
        Client clientWithoutLastName = new Client();
        clientWithoutLastName.setEmail("test@example.com");
        clientWithoutLastName.setFirstName("John");
        clientWithoutLastName.setLastName("");

        String clientJson = objectMapper.writeValueAsString(clientWithoutLastName);

        // Act & Assert
        mockMvc.perform(post("/api/clients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(clientJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createClient_WithMissingEmail_ShouldReturnBadRequest() throws Exception {
        // Arrange
        Client clientWithoutEmail = new Client();
        clientWithoutEmail.setEmail("");
        clientWithoutEmail.setFirstName("John");
        clientWithoutEmail.setLastName("Doe");

        String clientJson = objectMapper.writeValueAsString(clientWithoutEmail);

        // Act & Assert
        mockMvc.perform(post("/api/clients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(clientJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createClient_WithInternalServerError_ShouldReturnInternalServerError() throws Exception {
        // Arrange
        when(clientService.createClient(any(Client.class)))
                .thenThrow(new RuntimeException("Database connection failed"));

        String clientJson = objectMapper.writeValueAsString(testClient);

        // Act & Assert
        mockMvc.perform(post("/api/clients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(clientJson))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("An error occurred while creating the client"));

        verify(clientService, times(1)).createClient(any(Client.class));
    }

}
