# Roadmap de Implementación

Este roadmap divide el desarrollo de **E-Commerce Thomas** en fases incrementales para asegurar una entrega constante de valor y calidad.

## Fase 1: Cimientos y Gestión de Productos
- [x] Configuración inicial del proyecto y conexión a MySQL.
- [x] Definición de la entidad `Product` (enfoque en tecnología: laptops, smartphones, etc.).
- [x] Implementación de CRUD básico para Productos.
- [x] Pruebas unitarias para el repositorio y servicio de productos.

## Fase 2: Usuarios e Inventario
- [x] Creación de la entidad `User`.
- [x] Implementación de la gestión de `Inventory` (relación uno a uno o uno a muchos con productos).
- [x] Lógica para actualizar stock al crear productos.
- [x] Validaciones de entrada de datos.

## Fase 3: Órdenes y Lógica de Negocio (Core)
- [x] Creación de la entidad `Order` y `OrderItem`.
- [x] Implementación del flujo de creación de órdenes.
- [x] Validación de disponibilidad de stock antes de confirmar una orden.
- [x] Reducción de inventario tras la confirmación de la orden.

## Fase 4: Verificación y Cobertura (JaCoCo)
- [x] Configuración de JaCoCo para medición de cobertura de código.
- [x] Verificación de pruebas unitarias en todas las capas de servicio existentes (Product, User, Inventory, Order).
- [x] Exclusión de controladores y clase de aplicación del reporte de cobertura.
- [x] Asegurar una cobertura mínima del 80% en la lógica de negocio.
- [x] Generación y revisión de reportes de cobertura.

## Fase 5: Sistema de Descuentos (Casos Especiales)
- [x] Implementación de descuento por rango de tiempo (10%), el rango de tiempo debe ser parametrizable.
- [x] Implementación de funcionalidad de pedido aleatorio con descuento (50%).
- [x] Lógica para identificar "Clientes Frecuentes" y aplicar descuento adicional (5%). Debe aplicarse al top 5 % de los clientes mas frecuentes
- [x] Pruebas unitarias y de integración para los escenarios de descuentos combinados con JUnit 5 y Mockito.

## Fase 6: Autenticación y Seguridad (Spring Security)
- [x] Configuración de Spring Security y encriptación de contraseñas.
- [x] Extensión de la entidad `User` para soportar contraseñas y roles (ADMIN, VENDEDOR, COMPRADOR).
- [x] Implementación de `UserDetailsService` para autenticación desde base de datos.
- [x] Protección de endpoints según roles.
- [x] Pruebas de integración para escenarios de acceso autorizado y denegado.

## Fase 7: Fase Auditoría
- [x] Implementación de `AuditableEntity` como clase base para persistencia de metadatos (fecha creación, modificación, usuario).
- [x] Integración de `AuditorAware` con Spring Security para capturar el usuario autenticado automáticamente.
- [x] Configuración global mediante `@EnableJpaAuditing`.
- [x] Actualización del modelo `Product` para incluir asociación con el usuario creador (debe tener rol `VENDEDOR`).
- [x] Implementación de auditoría completa para las acciones CRUD en los módulos de:
    - Inventarios.
    - Productos.
    - Usuarios.

## Fase 8: Reportes y Disponibilidad
- [ ] Implementación de reportes de negocio:
  - Productos activos.
  - Top 5 de lo más vendido.
  - Top 5 de los clientes frecuentes (reutilizando la consulta `findTopFrequentUserIds` existente).
- [ ] Actualización de la entidad `Product` para incluir el campo `active`.
- [ ] Refactorización de servicios para filtrar productos por estado activo en las consultas públicas.


## Fase 9: Excelencia Técnica y Documentación
- [ ] Integración de herramientas de análisis estático (Checkstyle/SonarLint).
- [ ] Documentación completa de la API con Swagger/OpenAPI.
- [ ] Refactorización para asegurar cumplimiento de principios SOLID.

## Fase 10: Contenerización y Cierre
- [ ] Creación de `Dockerfile` para la aplicación Spring Boot.
- [ ] Configuración de `docker-compose.yml` (App + MySQL).
- [ ] Guía final de ejecución en el `README.md`.