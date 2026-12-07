# Plan de Trabajo - Fase 3: Órdenes y Lógica de Negocio (Core)

1. **Configuración de Dominio (Entidades)**
   - Crear el Enum `OrderStatus`.
   - Crear la entidad `Order` con soporte para `OrderItem` y lista de descuentos.
   - Crear la entidad `OrderItem`.
   - Mapear relaciones con `User` y `Product`.

2. **Capa de Persistencia (Repositories)**
   - Crear `OrderRepository`.
   - Crear `OrderItemRepository`.

3. **Capa de Servicio (Business Logic)**
   - Implementar `OrderService`.
   - Desarrollar lógica de validación de stock parcial.
   - Implementar mecanismo de respuesta con "warnings" para items sin stock suficiente.
   - Implementar reducción de stock en `InventoryService` vinculada a la confirmación de la orden.

4. **Capa de Controladores (API)**
   - Crear `OrderController`.
   - Implementar endpoint POST para creación de órdenes utilizando `OrderRequestDTO` y `OrderResponseDTO`.
   - Implementar endpoints GET para consulta de órdenes por usuario e ID.

5. **Validación y Pruebas**
   - Pruebas unitarias para `OrderService` cubriendo:
     - Creación de orden exitosa (stock total).
     - Creación de orden parcial (con warnings).
     - Cancelación de orden (stock cero para todos los productos).
   - Pruebas unitarias para `OrderService` (completado).
   - Verificar integridad referencial en la base de datos.
