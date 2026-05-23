package com.micros.productos.pedidos;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository repository;

    @Mock
    private ClienteClient clienteClient;

    @Mock
    private InventoryClient inventoryClient;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @InjectMocks
    private PedidoService service;

    @Test
    void registrarPedido_creaPedido_yPublicaEvento() {
        PedidoService.PedidoRequest request = new PedidoService.PedidoRequest(1L, 2L, 3);
        Pedido saved = new Pedido();
        saved.setId(10L);
        saved.setClienteId(1L);
        saved.setProductoId(2L);
        saved.setCantidad(3);

        when(clienteClient.existsById(1L)).thenReturn(true);
        when(repository.save(any(Pedido.class))).thenReturn(saved);

        Pedido result = service.registrarPedido(request);

        assertEquals(10L, result.getId());
        verify(inventoryClient).reservarStock(2L, 3);
        verify(kafkaTemplate).send(eq(PedidoService.PEDIDOS_TOPIC), eq("Pedido recibido correctamente: 10"));
    }

    @Test
    void registrarPedido_falla_siClienteNoExiste() {
        PedidoService.PedidoRequest request = new PedidoService.PedidoRequest(1L, 2L, 3);
        when(clienteClient.existsById(1L)).thenReturn(false);

        assertThrows(IllegalStateException.class, () -> service.registrarPedido(request));

        verify(repository, never()).save(any(Pedido.class));
    }
}
