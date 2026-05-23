package com.micros.productos.pedidos;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class InventoryClient {

    private final RestTemplate restTemplate;
    private final RestTemplate plainRestTemplate;

    @Value("${inventory.service.url:http://localhost:8764}")
    private String inventoryServiceUrl;

    public InventoryClient(
            @Qualifier("loadBalancedRestTemplate") RestTemplate restTemplate,
            @Qualifier("restTemplate") RestTemplate plainRestTemplate) {
        this.restTemplate = restTemplate;
        this.plainRestTemplate = plainRestTemplate;
    }

    public void reservarStock(Long productoId, Integer cantidad) {
        try {
            restTemplate.postForEntity(
                    "http://inventory/api/productos/{id}/reservar",
                    new ReservaRequest(cantidad),
                    Void.class,
                    productoId
            );
        } catch (HttpClientErrorException.NotFound ex) {
            throw new IllegalStateException("Producto no encontrado", ex);
        } catch (HttpClientErrorException.Conflict ex) {
            throw new IllegalStateException("Stock insuficiente", ex);
        } catch (RestClientException | IllegalStateException ex) {
            reservarStockFallback(productoId, cantidad, ex);
        }
    }

    private void reservarStockFallback(Long productoId, Integer cantidad, Exception discoveryEx) {
        try {
            plainRestTemplate.postForEntity(
                    inventoryServiceUrl + "/api/productos/{id}/reservar",
                    new ReservaRequest(cantidad),
                    Void.class,
                    productoId
            );
        } catch (HttpClientErrorException.NotFound ex) {
            throw new IllegalStateException("Producto no encontrado", ex);
        } catch (HttpClientErrorException.Conflict ex) {
            throw new IllegalStateException("Stock insuficiente", ex);
        } catch (RestClientException ex) {
            throw new IllegalStateException("No se pudo comunicar con el servicio inventory", ex);
        }
    }

    public record ReservaRequest(Integer cantidad) {
    }
}
