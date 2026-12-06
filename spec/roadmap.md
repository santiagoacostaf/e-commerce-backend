# Roadmap de Implementación

Este roadmap divide el desarrollo de **E-Commerce Thomas** en fases incrementales para asegurar una entrega constante de valor y calidad.

## Fase 1: Cimientos y Gestión de Productos
- [x] Configuración inicial del proyecto y conexión a MySQL.
- [x] Definición de la entidad `Product` (enfoque en tecnología: laptops, smartphones, etc.).
- [x] Implementación de CRUD básico para Productos.
- [x] Pruebas unitarias para el repositorio y servicio de productos.

## Fase 2: Usuarios e Inventario
- [ ] Creación de la entidad `User`.
- [ ] Implementación de la gestión de `Inventory` (relación uno a uno o uno a muchos con productos).
- [ ] Lógica para actualizar stock al crear productos.
- [ ] Validaciones de entrada de datos.

## Fase 3: Órdenes y Lógica de Negocio (Core)
- [ ] Creación de la entidad `Order` y `OrderItem`.
- [ ] Implementación del flujo de creación de órdenes.
- [ ] Validación de disponibilidad de stock antes de confirmar una orden.
- [ ] Reducción de inventario tras la confirmación de la orden.

## Fase 4: Capa de Servicios
- [ ] Implementación de la lógica de negocio en clases de servicio.
- [ ] Conexión de los servicios con la capa de dominio (entidades y lógica core).
- [ ] Inyección de dependencias para desacoplamiento.
- [ ]  Pruebas unitarias de servicios con JUnit 5 y Mockito.

## Fase 5: Capa de Controladores y API
- [ ] Creación de controladores REST para exponer las funcionalidades.
- [ ] Mapeo de Endpoints siguiendo principios RESTful.
- [ ] Implementación de DTOs (Data Transfer Objects) para transferencia de datos segura.
- [ ] Manejo global de excepciones y respuestas estandarizadas.
- [ ] Pruebas unitarias de controladores con JUnit 5 y Mockito (MockMvc).

## Fase 6: Sistema de Descuentos (Casos Especiales)
- [ ] Implementación de descuento por rango de tiempo (10%).
- [ ] Implementación de funcionalidad de pedido aleatorio con descuento (50%).
- [ ] Lógica para identificar "Clientes Frecuentes" y aplicar descuento adicional (5%).
- [ ] Pruebas unitarias y de integración para los escenarios de descuentos combinados con JUnit 5 y Mockito.

## Fase 7: Excelencia Técnica y Documentación
- [ ] Integración de herramientas de análisis estático (Checkstyle/SonarLint).
- [ ] Documentación completa de la API con Swagger/OpenAPI.
- [ ] Refactorización para asegurar cumplimiento de principios SOLID.

## Fase 8: Contenerización y Cierre
- [ ] Creación de `Dockerfile` para la aplicación Spring Boot.
- [ ] Configuración de `docker-compose.yml` (App + MySQL).
- [ ] Guía final de ejecución en el `README.md`.
