# Criterios de Validación - Fase 5

## Funcionalidad de Descuentos
- [x] El descuento temporal del 10% se aplica correctamente cuando la hora del servidor está dentro del rango definido.
- [x] El descuento aleatorio del 50% se activa con la frecuencia esperada (validación mediante tests estadísticos o mocks).
- [x] El descuento de cliente frecuente del 5% se aplica solo al top 5% de usuarios con más órdenes.
- [x] Los descuentos se reflejan correctamente en el `totalPrice` de la orden y se listan en el detalle de la misma.

## Calidad de Código y Cobertura
- [x] Las nuevas clases de estrategias y el servicio de descuentos deben tener una cobertura del 100% en tests unitarios.
- [x] La cobertura global de la lógica de negocio (paquete `service`) debe mantenerse por encima del 80%.
- [x] No se deben introducir regresiones en el flujo básico de creación de órdenes.

## Documentación
- [x] Los parámetros de configuración para el rango de tiempo están documentados.
