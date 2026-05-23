# Microservicios de pedidos

Este workspace contiene servicios Spring Boot con Eureka, Gateway y Kafka:

- `inventory`: CRUD de productos + reserva de stock
- `clients`: CRUD de clientes
- `productos`: registro de pedidos y publicación en Kafka
- `notificaciones`: consumidor Kafka que imprime el mensaje
- `gateway`: API Gateway
- `eurecas`: servidor Eureka

## Flujo de pedidos

1. `productos` valida el cliente en `clients`.
2. `productos` reserva stock en `inventory`.
3. Si todo está OK, guarda el pedido y publica en `pedidos-topic`.
4. `notificaciones` consume el evento y muestra `Pedido recibido correctamente`.

## Endpoints clave

- `POST /api/pedidos` (productos): registra un pedido.
- `POST /api/productos/{id}/reservar` (inventory): descuenta stock.
- `GET /api/clientes/{id}` (clients): valida cliente.

## Ejemplo de pedido

Solicitud:

```json
{
  "clienteId": 1,
  "productoId": 2,
  "cantidad": 3
}
```

Respuesta exitosa:

```json
{
  "mensaje": "Pedido recibido correctamente",
  "pedido": {
    "id": 10,
    "clienteId": 1,
    "productoId": 2,
    "cantidad": 3
  }
}
```
