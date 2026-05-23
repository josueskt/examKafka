package com.micros.notificaciones;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PedidoListener {

    @KafkaListener(topics = "pedidos-topic", groupId = "notificaciones-group")
    public void onPedido(String mensaje) {
        System.out.println(mensaje);
    }
}
