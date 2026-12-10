# Criterios de Validación: Fase 8 - Reportes y Disponibilidad

## Validación de Disponibilidad de Productos
- [ ] El campo `active` en la base de datos para la tabla `products` se inicializa por defecto en `true`.
- [ ] Al listar productos mediante el endpoint público, solo se muestran aquellos con `active=true`.
- [ ] Un usuario con rol `ADMIN` o `VENDEDOR` puede cambiar el estado `active` de un producto.
- [ ] Los productos con `active=false` siguen existiendo en la base de datos pero no son visibles en las consultas generales de compra.

## Validación de Reportes
- [ ] **Productos Activos**: El reporte retorna la lista correcta y completa de productos activos, incluyendo sus detalles (Nombre, SKU, Stock, Precio).
- [ ] **Top 5 Vendidos**: El reporte identifica correctamente los 5 productos con mayor volumen de ventas acumulado en las órdenes confirmadas.
- [ ] **Top 5 Clientes**: El reporte retorna los 5 clientes con más compras, coincidiendo con la lógica aplicada para el descuento de cliente frecuente (top 5%).

## Validación Técnica y Seguridad
- [ ] El acceso a los endpoints de reportes (`/api/reports/**`) está restringido a usuarios con rol `ADMIN`.
- [ ] Las consultas de reportes no impactan significativamente el tiempo de respuesta del servidor (latencia < 500ms para datos moderados).
- [ ] Se cuenta con pruebas unitarias que cubren los nuevos métodos en repositorios y servicios con una cobertura > 80%.
- [ ] El proyecto compila y se ejecuta sin errores tras los cambios.
