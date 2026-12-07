# Requerimientos - Fase 3: Órdenes y Lógica de Negocio (Core)

## Alcance
Implementar el núcleo del sistema de transacciones: creación de órdenes, gestión de detalles de orden (items), validación de stock y aplicación preliminar de la estructura de descuentos.

## Decisiones Técnicas
- **Entidad Order**:
    - Campos: `id`, `user` (ManyToOne), `orderDate`, `totalPrice`, `status` (Enum: PENDING, CONFIRMED, SHIPPED, etc.), `shippingAddress`.
    - Relación: `OneToMany` con `OrderItem`.
    - Soporte para descuentos: Lista de descuentos aplicados (para compatibilidad con Fase 6).
- **Entidad OrderItem**:
    - Campos: `id`, `order` (ManyToOne), `product` (ManyToOne), `quantity`, `price` (precio capturado en el momento de la compra).
- **Flujo de Negocio**:
    - Al crear una orden, el estado inicial es `PENDING`.
    - Se valida el stock en `Inventory`.
    - **Lógica de Stock Parcial**: Si un producto no tiene stock suficiente, se procesa la cantidad disponible y se genera un aviso (warning) al usuario indicando qué productos y qué cantidades no pudieron ser procesadas.
    - Si después de procesar todos los ítems la orden no contiene ningún producto (stock cero para todos), el estado cambia a `CANCELLED`.
    - El estado cambia a `CONFIRMED` tras la validación y reserva de stock exitosa (al menos parcial).
- **Interfaz (DTOs)**:
    - `OrderRequestDTO`: Recibe `userId`, `shippingAddress` y una lista de `items` (`productId`, `quantity`).
    - `OrderResponseDTO`: Devuelve `orderId`, `userId`, `shippingAddress`, `totalPrice`, `status`, una lista de `warnings` y una lista de `items` detallados.
    - `OrderItemResponseDTO`: Incluye `productId`, `productName`, `quantity` y `price` (unitario).
- **Persistencia**: Uso de `@Transactional` para asegurar que la reducción de inventario y la creación de la orden ocurran de forma atómica.

## Contexto
Esta fase conecta las entidades de Productos, Usuarios e Inventario creadas en las fases anteriores, habilitando la funcionalidad transaccional principal del e-commerce.
