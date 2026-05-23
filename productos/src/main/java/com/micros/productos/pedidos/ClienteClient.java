package com.micros.productos.pedidos;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class ClienteClient {

    private final RestTemplate restTemplate;
    private final RestTemplate plainRestTemplate;

    @Value("${clients.service.url:http://localhost:8763}")
    private String clientsServiceUrl;

    public ClienteClient(
            @Qualifier("loadBalancedRestTemplate") RestTemplate restTemplate,
            @Qualifier("restTemplate") RestTemplate plainRestTemplate) {
        this.restTemplate = restTemplate;
        this.plainRestTemplate = plainRestTemplate;
    }

    public boolean existsById(Long clienteId) {
        try {
            ResponseEntity<ClienteResponse> response = restTemplate.getForEntity(
                    "http://clients/api/clientes/{id}",
                    ClienteResponse.class,
                    clienteId
            );
            return response.getStatusCode().is2xxSuccessful() && response.getBody() != null;
        } catch (HttpClientErrorException.NotFound ex) {
            return false;
        } catch (RestClientException | IllegalStateException ex) {
            return existsByIdFallback(clienteId, ex);
        }
    }

    private boolean existsByIdFallback(Long clienteId, Exception discoveryEx) {
        try {
            ResponseEntity<ClienteResponse> response = plainRestTemplate.getForEntity(
                    clientsServiceUrl + "/api/clientes/{id}",
                    ClienteResponse.class,
                    clienteId
            );
            return response.getStatusCode().is2xxSuccessful() && response.getBody() != null;
        } catch (HttpClientErrorException.NotFound ex) {
            return false;
        } catch (RestClientException ex) {
            throw new IllegalStateException("No se pudo comunicar con el servicio clients", ex);
        }
    }

    public record ClienteResponse(Long id, String nombre, String email) {
    }
}
