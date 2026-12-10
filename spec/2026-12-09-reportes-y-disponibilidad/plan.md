# Plan de Trabajo: Fase 8 - Reportes y Disponibilidad

## Tarea 1: Lógica de Disponibilidad de Productos
1.  **Repository**: Añadir método `findAllByActiveTrue()` en `ProductRepository`.
2.  **Controller**:
    *   Exponer el estado de activación en el DTO de Producto si es necesario.

## Tarea 2: Implementación de Reportes
1.  **Reporte de Productos Activos**:
    *   Implementar endpoint GET `/api/reports/active-products` que retorne la lista de productos con `active=true`.
2.  **Reporte de Top 5 Vendidos**:
    *   Crear consulta en `OrderRepository` o `OrderItemRepository` que agrupe por producto y sume las cantidades vendidas, ordenada descendentemente con límite 5.
    *   Crear endpoint GET `/api/reports/top-selling`.
3.  **Reporte de Top 5 Clientes Frecuentes**:
    *   Utilizar la consulta `findTopFrequentUserIds` existente.
    *   Implementar lógica en `UserService` para obtener los detalles de estos 5 usuarios.
    *   Crear endpoint GET `/api/reports/frequent-customers`.

## Tarea 3: Seguridad y Pruebas
1.  **Seguridad**: Configurar en `SecurityConfig` que los endpoints de `/api/reports/**` sean accesibles solo por `ADMIN`.
2.  **Tests**:
    *   Unitarios para las nuevas consultas en Repositorios.
    *   Unitarios para la lógica de filtrado en Servicios.
    *   Integración para verificar la seguridad de los endpoints de reportes.
