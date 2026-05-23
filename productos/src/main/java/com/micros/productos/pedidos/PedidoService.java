package com.micros.productos.pedidos;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PedidoService {

    public static final String PEDIDOS_TOPIC = "pedidos-topic";

    private final PedidoRepository repository;
    private final ClienteClient clienteClient;
    private final InventoryClient inventoryClient;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public List<Pedido> findAll() {
        return repository.findAll();
    }

    public Pedido findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public Pedido registrarPedido(PedidoRequest request) {
        validarRequest(request);

        if (!clienteClient.existsById(request.clienteId())) {
            throw new IllegalStateException("Cliente no registrado");
        }

        inventoryClient.reservarStock(request.productoId(), request.cantidad());

        Pedido pedido = new Pedido();
        pedido.setClienteId(request.clienteId());
        pedido.setProductoId(request.productoId());
        pedido.setCantidad(request.cantidad());

        Pedido saved = repository.save(pedido);
        kafkaTemplate.send(PEDIDOS_TOPIC, "Pedido recibido correctamente: " + saved.getId());
        return saved;
    }

    private void validarRequest(PedidoRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("El pedido es requerido");
        }
        if (request.clienteId() == null || request.productoId() == null) {
            throw new IllegalArgumentException("clienteId y productoId son requeridos");
        }
        if (request.cantidad() == null || request.cantidad() <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
    }

    public record PedidoRequest(Long clienteId, Long productoId, Integer cantidad) {
    }
}
