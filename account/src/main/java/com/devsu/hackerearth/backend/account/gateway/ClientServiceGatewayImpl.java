package com.devsu.hackerearth.backend.account.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.devsu.hackerearth.backend.account.exception.ResourceNotFoundException;
import com.devsu.hackerearth.backend.account.model.dto.ClientLookupDto;

@Component
public class ClientServiceGatewayImpl implements ClientServiceGateway {

    private final RestTemplate restTemplate;
    private final String clientServiceBaseUrl;

    private static final String CLIENT_ENDPOINT = "/api/clients/{id}";

    public ClientServiceGatewayImpl(
            RestTemplate restTemplate,
            @Value("${client.service.url}") String clientServiceBaseUrl) {

        this.restTemplate = restTemplate;
        this.clientServiceBaseUrl = clientServiceBaseUrl;
    }

    @Override
    public ClientLookupDto getClientDetails(Long clientId) {
        String url = clientServiceBaseUrl + CLIENT_ENDPOINT;

        try {
            // Realiza la llamada GET al endpoint del microservicio de clientes
            ResponseEntity<ClientLookupDto> response = restTemplate.getForEntity(
                    url,
                    ClientLookupDto.class,
                    clientId);

            // Verifica el código de estado HTTP
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return response.getBody();
            } else {
                // Esto podría ocurrir si el servicio de clientes retorna 200 pero sin cuerpo
                throw new ResourceNotFoundException("Respuesta nula del Cliente ID: " + clientId);
            }
        } catch (HttpClientErrorException e) {
            // Manejo de errores HTTP 4xx (como 404 NOT FOUND)
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new ResourceNotFoundException(
                        "Cliente no encontrado en el servicio de clientes con ID: " + clientId);
            }
            // Relanza cualquier otro error HTTP 4xx (e.g., 400 Bad Request)
            throw new RuntimeException("Error al comunicarse con el servicio de clientes. Código: " + e.getStatusCode(),
                    e);
        } catch (Exception e) {
            // Manejo de errores de conexión o I/O
            throw new RuntimeException("Error de conexión al servicio de clientes.", e);
        }
    }
}