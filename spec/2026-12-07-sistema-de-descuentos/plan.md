# Plan de Trabajo - Fase 5: Sistema de Descuentos

1. **Arquitectura de Descuentos**
    - Definir la interfaz `DiscountStrategy`.
    - Implementar un `DiscountService` que coordine la aplicación de estrategias.
2. **Implementación de Estrategias**
    - Crear `TimeRangeDiscountStrategy` con parámetros configurables.
    - Crear `RandomDiscountStrategy` usando lógica de probabilidad.
    - Crear `FrequentCustomerDiscountStrategy` con consulta a repositorio de órdenes.
3. **Integración con OrderService**
    - Modificar el flujo de creación de órdenes para invocar al `DiscountService`.
    - Asegurar que los descuentos se guarden en la base de datos asociados a la orden.
4. **Pruebas Unitarias e Integración**
    - Tests para cada estrategia de forma aislada.
    - Tests de integración para verificar la combinación de descuentos.
    - Mockeo de tiempos y aleatoriedad para asegurar repetibilidad.
5. **Documentación y Ajustes Finales**
    - Actualizar el README con la configuración de los descuentos temporales.
