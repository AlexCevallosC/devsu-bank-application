package com.devsu.hackerearth.backend.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.devsu.hackerearth.backend.client.controller.ClientController;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.model.dto.PartialClientDto;
import com.devsu.hackerearth.backend.client.service.ClientService;

@SpringBootTest
public class sampleTest {

    private ClientService clientService;
    private ClientController clientController;

    private final Long CLIENT_ID = 1L;
    private ClientDto testClient;
    private List<ClientDto> clientList;

    @BeforeEach
    void setUp() {
        // Inicializar Mocks y Controller
        clientService = mock(ClientService.class);
        clientController = new ClientController(clientService);

        // Configurar datos base
        testClient = new ClientDto(
                CLIENT_ID,
                "1712345678",
                "Jose Lema",
                "1234",
                "Masculino",
                30,
                "Amazonas y NNUU",
                "098745874",
                true);
        clientList = Arrays.asList(
                testClient,
                new ClientDto(2L, "050111222", "Mariela Gomez", "5678", "Femenino", 25, "9 de Octubre", "0999888777",
                        true));
    }

    @Test
    void createClientTest() {
        // Arrange
        when(clientService.create(any(ClientDto.class))).thenReturn(testClient);

        // Act
        ResponseEntity<ClientDto> response = clientController.create(testClient);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(testClient, response.getBody());
        verify(clientService, times(1)).create(any(ClientDto.class));
    }

    @Test
    void getAllClientsTest() {
        // Arrange
        when(clientService.getAll()).thenReturn(clientList);

        // Act
        ResponseEntity<List<ClientDto>> response = clientController.getAll();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        verify(clientService, times(1)).getAll();
    }

    @Test
    void getClientByIdTest() {
        // Arrange
        when(clientService.getById(CLIENT_ID)).thenReturn(testClient);

        // Act
        ResponseEntity<ClientDto> response = clientController.get(CLIENT_ID);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(testClient, response.getBody());
        verify(clientService, times(1)).getById(CLIENT_ID);
    }

    @Test
    void updateClientTest() {
        // Arrange
        // DTO con datos actualizados (e.g., dirección y teléfono)
        ClientDto updatedData = new ClientDto(
                CLIENT_ID,
                "1712345678",
                "Jose Lema",
                "NUEVA_CLAVE",
                "Masculino",
                30,
                "Av. 6 de Diciembre",
                "0999555111",
                false // Cambiamos el estado
        );

        when(clientService.update(any(ClientDto.class))).thenReturn(updatedData);

        // Act
        // El controlador debe inyectar el ID en el DTO antes de llamar al servicio
        ResponseEntity<ClientDto> response = clientController.update(CLIENT_ID, updatedData);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Av. 6 de Diciembre", response.getBody().getAddress());
        assertEquals(false, response.getBody().isActive());
        // Verificamos que se llamó al servicio con el ID y el DTO
        verify(clientService, times(1)).update(any(ClientDto.class));
    }

    @Test
    void partialUpdateClientTest() {
        // Arrange
        // Creamos un DTO parcial para cambiar solo isActive a false
        PartialClientDto partialData = new PartialClientDto(false);

        // El servicio debe retornar el cliente con el cambio aplicado
        ClientDto partiallyUpdated = new ClientDto(
                CLIENT_ID, "1712345678", "Jose Lema", "1234", "Masculino", 30, "Amazonas y NNUU", "098745874", false);

        when(clientService.partialUpdate(eq(CLIENT_ID), any(PartialClientDto.class))).thenReturn(partiallyUpdated);

        // Act
        ResponseEntity<ClientDto> response = clientController.partialUpdate(CLIENT_ID, partialData);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(false, response.getBody().isActive()); // Verifica que el campo isActive se actualizó
        verify(clientService, times(1)).partialUpdate(eq(CLIENT_ID), any(PartialClientDto.class));
    }

    @Test
    void deleteClientTest() {
        // Arrange
        // Mockito.doNothing() se usa para métodos void
        doNothing().when(clientService).deleteById(CLIENT_ID);

        // Act
        ResponseEntity<Void> response = clientController.delete(CLIENT_ID);

        // Assert
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        // Verificamos que se llamó al método delete del servicio
        verify(clientService, times(1)).deleteById(CLIENT_ID);
    }
}
