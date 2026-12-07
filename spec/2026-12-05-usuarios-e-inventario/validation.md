# Validación - Fase 2: Usuarios e Inventario

Para considerar que la implementación de esta fase es exitosa y puede ser integrada a `master`, se deben cumplir los siguientes criterios:

## Pruebas de Funcionalidad
- [x] Los usuarios pueden ser creados, consultados, actualizados y eliminados mediante la API.
- [x] Al crear un producto, se crea automáticamente un registro en `Inventory` con cantidad 0 (o la cantidad inicial proporcionada).
- [x] Es posible crear registros de inventario manualmente mediante POST `/api/inventory`.
- [x] Es posible actualizar la cantidad en `Inventory` para un producto específico mediante PATCH `/api/inventory/{id}/quantity`.
- [x] Los endpoints de `User` e `Inventory` retornan los códigos de estado HTTP correctos (201 Created, 200 OK, etc.).

## Pruebas Técnicas
- [x] Cobertura de pruebas unitarias para `UserService` y `InventoryService` superior al 80%.
- [x] Las pruebas unitarias utilizan JUnit 5 y Mockito.
- [x] El proyecto compila sin errores mediante `./mvnw clean compile`.
- [x] La base de datos MySQL refleja las nuevas tablas `users` e `inventories` con sus respectivas relaciones.

## Criterios de Calidad
- [x] El código sigue la arquitectura de capas definida en `tech-stack.md`.
- [x] No hay errores de análisis estático detectados (si se aplican herramientas).
