package com.micros.inventory.productos;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class categoriaClient {

    private final RestTemplate restTemplate;
    private final RestTemplate plainRestTemplate;

    @Value("${productos.service.url:http://localhost:8762}")
    private String productosServiceUrl;

    public categoriaClient(
            @Qualifier("loadBalancedRestTemplate") RestTemplate restTemplate,
            @Qualifier("restTemplate") RestTemplate plainRestTemplate) {
        this.restTemplate = restTemplate;
        this.plainRestTemplate = plainRestTemplate;
    }

    public boolean existsById(Long categoriaId) {
        try {
            ResponseEntity<categoriaResponse> response = restTemplate.getForEntity(
                    "http://productos/api/categorias/{id}",
                    categoriaResponse.class,
                    categoriaId
            );
            return response.getStatusCode().is2xxSuccessful() && response.getBody() != null;
        } catch (HttpClientErrorException.NotFound ex) {
            return false;
        } catch (RestClientException | IllegalStateException ex) {
            // RestClientException: network/timeout error
            // IllegalStateException: Eureka "No instances available for: productos"
            return existsByIdFallback(categoriaId, ex);
        }
    }

    private boolean existsByIdFallback(Long categoriaId, Exception discoveryEx) {
        try {
            ResponseEntity<categoriaResponse> response = plainRestTemplate.getForEntity(
                    productosServiceUrl + "/api/categorias/{id}",
                    categoriaResponse.class,
                    categoriaId
            );
            return response.getStatusCode().is2xxSuccessful() && response.getBody() != null;
        } catch (HttpClientErrorException.NotFound ex) {
            return false;
        } catch (RestClientException ex) {
            throw new IllegalStateException("No se pudo comunicar con el servicio productos", ex);
        }
    }

    public record categoriaResponse(Long id, String nane) {
    }
}
