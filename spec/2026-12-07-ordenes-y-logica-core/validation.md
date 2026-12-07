# Validación - Fase 3: Órdenes y Lógica de Negocio (Core)

## Criterios de Éxito
- [x] Es posible crear una orden vinculada a un usuario existente.
- [x] La API utiliza `OrderRequestDTO` para recibir datos y `OrderResponseDTO` para las respuestas, incluyendo el detalle de los items con el nombre del producto.
- [x] La orden descuenta correctamente la cantidad de productos del `Inventory`.
- [x] Si no hay stock suficiente para la cantidad solicitada de un producto, la orden se procesa con la cantidad disponible en inventario y devuelve un warning en el DTO de respuesta.
- [x] Si todos los productos de la orden están agotados, el estado de la orden es `CANCELLED` y se devuelve un aviso explicativo.
- [x] El precio almacenado en `OrderItem` es el precio actual del `Product` al momento de la compra.
- [x] El estado de la orden transiciona de `PENDING` a `CONFIRMED` automáticamente si hay ítems válidos.

## Pruebas Técnicas
- [x] Cobertura de pruebas unitarias para `OrderService` > 80% (JUnit 5 + Mockito).
- [ ] Implementación de pruebas para `OrderController` utilizando MockMvc (Pendiente de corrección de entorno/dependencias).
- [x] El proyecto compila correctamente (`./mvnw clean compile`).
- [x] Las tablas `orders` y `order_items` se crean correctamente en MySQL.

## Calidad
- [x] Uso correcto de `@Transactional` en la lógica de creación de órdenes.
- [x] Separación clara de responsabilidades entre el controlador, el servicio y el dominio.
