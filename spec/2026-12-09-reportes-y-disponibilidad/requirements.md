# Requerimientos: Fase 8 - Reportes y Disponibilidad

## Contexto
El sistema requiere proporcionar información estratégica para la toma de decisiones mediante reportes de negocio. Además, es necesario controlar la visibilidad de los productos en la plataforma para permitir desactivar aquellos que no deben ser mostrados al público (por falta de stock prolongada, descontinuación, etc.).

## Alcance
1.  **Gestión de Estado de Productos**:
    *   Soportar el campo `active` en la entidad `Product` (ya añadido físicamente, falta lógica de negocio).
    *   Asegurar que las consultas públicas (catálogo) solo retornen productos activos.
2.  **Reportes de Negocio**:
    *   **Productos Activos**: Listado detallado de productos marcados como activos.
    *   **Top 5 de lo más vendido**: Identificar los 5 productos con mayor cantidad total vendida.
    *   **Top 5 de Clientes Frecuentes**: Listado de los 5 usuarios con más órdenes realizadas, reutilizando la lógica existente de identificación de clientes frecuentes.

## Decisiones Técnicas
*   **Filtrado Soft**: Se utilizará el campo `active` para realizar un filtrado a nivel de repositorio o servicio para no eliminar físicamente los productos.
*   **Reutilización de Consultas**: Para el reporte de clientes frecuentes se debe reutilizar el método `findTopFrequentUserIds` del `OrderRepository` para mantener consistencia con el sistema de descuentos.
*   **Agregaciones en DB**: Las consultas de "lo más vendido" se realizarán preferiblemente mediante JPQL o Native Queries con agregaciones (`SUM`, `COUNT`) para optimizar el rendimiento.
*   **Exposición de Datos**: Se crearán nuevos endpoints en los controladores correspondientes para exponer estos reportes en formato JSON.

## Restricciones
*   Solo usuarios con rol `ADMIN` o `VENDEDOR` (dependiendo del reporte) deberían tener acceso a los reportes de ventas y clientes.
*   Los reportes deben ser eficientes y no comprometer la estabilidad del sistema ante volúmenes crecientes de datos.
