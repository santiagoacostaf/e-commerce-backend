# Requerimientos - Fase 5: Sistema de Descuentos (Casos Especiales)

## Alcance
El objetivo de esta fase es implementar una lógica flexible y extensible para la aplicación de descuentos en las órdenes. Se deben cubrir tres escenarios específicos:
1. **Descuento Temporal**: 10% de descuento aplicado si la orden se realiza dentro de un rango de tiempo específico (configurable).
2. **Pedido Aleatorio (Flash Sale)**: 50% de descuento aplicado de forma aleatoria a ciertas órdenes.
3. **Cliente Frecuente**: 5% de descuento adicional para el top 5% de los clientes con mayor número de órdenes completadas.

## Decisiones Técnicas
- **Patrón Strategy**: Se implementará una interfaz `DiscountStrategy` para permitir que diferentes lógicas de descuento sean aplicadas de forma modular.
- **Configuración Parametrizable**: El rango de tiempo para el descuento temporal se definirá en `application.properties` o mediante una tabla de configuración para permitir cambios sin redeploy.
- **Lógica de Clientes Frecuentes**: Se realizará una consulta agregada en la base de datos para identificar el percentil 95 de actividad de los usuarios.
- **Combinación de Descuentos**: Se debe definir una precedencia o si son acumulativos (por defecto, se asumirá que se aplican sobre el subtotal de forma secuencial).
- **Persistencia**: La entidad `Order` ya tiene soporte para una lista de descuentos aplicados, la cual debe ser poblada durante esta fase.

## Contexto
Esta fase añade complejidad a la lógica de negocio (`OrderService`), requiriendo una separación clara de responsabilidades para mantener la mantenibilidad del código mientras se incentiva la fidelización del usuario.
