package com.example.moviesapi.service;

import com.example.moviesapi.model.Client;
import com.example.moviesapi.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private ClientService clientService;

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
    void getAllClients_ShouldReturnAllClients() {
        // Arrange
        Client client1 = new Client("client1@example.com", "Alice", "Smith");
        Client client2 = new Client("client2@example.com", "Bob", "Johnson");
        List<Client> expectedClients = Arrays.asList(client1, client2);

        when(clientRepository.findAll()).thenReturn(expectedClients);

        // Act
        List<Client> actualClients = clientService.getAllClients();

        // Assert
        assertNotNull(actualClients);
        assertEquals(2, actualClients.size());
        assertEquals("client1@example.com", actualClients.get(0).getEmail());
        assertEquals("client2@example.com", actualClients.get(1).getEmail());
        verify(clientRepository, times(1)).findAll();
    }

    @Test
    void getAllClients_WhenNoClientsExist_ShouldReturnEmptyList() {
        // Arrange
        when(clientRepository.findAll()).thenReturn(Arrays.asList());

        // Act
        List<Client> actualClients = clientService.getAllClients();

        // Assert
        assertNotNull(actualClients);
        assertTrue(actualClients.isEmpty());
        verify(clientRepository, times(1)).findAll();
    }

    @Test
    void getClientByEmail_WhenClientExists_ShouldReturnClient() {
        // Arrange
        String email = "test@example.com";
        when(clientRepository.findById(email)).thenReturn(Optional.of(testClient));

        // Act
        Optional<Client> result = clientService.getClientByEmail(email);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(email, result.get().getEmail());
        assertEquals("John", result.get().getFirstName());
        assertEquals("Doe", result.get().getLastName());
        verify(clientRepository, times(1)).findById(email);
    }

    @Test
    void getClientByEmail_WhenClientDoesNotExist_ShouldReturnEmptyOptional() {
        // Arrange
        String email = "nonexistent@example.com";
        when(clientRepository.findById(email)).thenReturn(Optional.empty());

        // Act
        Optional<Client> result = clientService.getClientByEmail(email);

        // Assert
        assertFalse(result.isPresent());
        verify(clientRepository, times(1)).findById(email);
    }

    @Test
    void createClient_WhenClientDoesNotExist_ShouldSaveAndReturnClient() {
        // Arrange
        when(clientRepository.existsById(testClient.getEmail())).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenReturn(testClient);

        // Act
        Client result = clientService.createClient(testClient);

        // Assert
        assertNotNull(result);
        assertEquals(testClient.getEmail(), result.getEmail());
        assertEquals(testClient.getFirstName(), result.getFirstName());
        assertEquals(testClient.getLastName(), result.getLastName());
        verify(clientRepository, times(1)).existsById(testClient.getEmail());
        verify(clientRepository, times(1)).save(testClient);
    }

    @Test
    void createClient_WhenClientAlreadyExists_ShouldThrowIllegalArgumentException() {
        // Arrange
        when(clientRepository.existsById(testClient.getEmail())).thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> clientService.createClient(testClient)
        );

        assertEquals(
            "A client with email 'test@example.com' already exists",
            exception.getMessage()
        );
        verify(clientRepository, times(1)).existsById(testClient.getEmail());
        verify(clientRepository, never()).save(any(Client.class));
    }

    @Test
    void createClient_WithNullEmail_ShouldThrowException() {
        // Arrange
        Client clientWithNullEmail = new Client();
        clientWithNullEmail.setEmail(null);
        clientWithNullEmail.setFirstName("John");
        clientWithNullEmail.setLastName("Doe");

        // Act & Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> clientService.createClient(clientWithNullEmail)
        );
    }

    @Test
    void createClient_WithEmptyFirstName_ShouldThrowException() {
        // Arrange
        Client clientWithEmptyFirstName = new Client();
        clientWithEmptyFirstName.setEmail("test@example.com");
        clientWithEmptyFirstName.setFirstName("");
        clientWithEmptyFirstName.setLastName("Doe");

        // Act & Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> clientService.createClient(clientWithEmptyFirstName)
        );
    }

    @Test
    void createClient_WithEmptyLastName_ShouldThrowException() {
        // Arrange
        Client clientWithEmptyLastName = new Client();
        clientWithEmptyLastName.setEmail("test@example.com");
        clientWithEmptyLastName.setFirstName("John");
        clientWithEmptyLastName.setLastName("");

        // Act & Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> clientService.createClient(clientWithEmptyLastName)
        );
    }

    @Test
    void createClient_WithValidData_ShouldSetTimestamps() {
        // Arrange
        Client newClient = new Client("new@example.com", "Jane", "Smith");
        when(clientRepository.existsById(newClient.getEmail())).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> {
            Client savedClient = invocation.getArgument(0);
            savedClient.setCreatedAt(LocalDateTime.now());
            savedClient.setUpdatedAt(LocalDateTime.now());
            return savedClient;
        });

        // Act
        Client result = clientService.createClient(newClient);

        // Assert
        assertNotNull(result.getCreatedAt());
        assertNotNull(result.getUpdatedAt());
        verify(clientRepository, times(1)).save(newClient);
    }
}
