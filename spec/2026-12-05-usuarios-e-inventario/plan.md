# Plan de Trabajo - Fase 2: Usuarios e Inventario

Este documento detalla los grupos de tareas numeradas para la implementación de la Fase 2.

1. **Configuración de Dominio (Entidades)**
   - Crear la entidad `User` con campos: `id`, `nombre`, `apellidos`, `correo`.
   - Crear la entidad `Inventory` con campos: `id`, `producto` (relación con `Product`), `cantidad`.
   - Mapear las relaciones JPA adecuadamente.

2. **Capa de Persistencia (Repositories)**
   - Crear `UserRepository`.
   - Crear `InventoryRepository`.

3. **Capa de Servicio (Business Logic)**
   - Implementar `UserService` para gestión de usuarios.
   - Implementar `InventoryService` para gestión de stock.
   - Implementar la lógica para crear un registro de inventario cuando se crea un nuevo producto.

4. **Capa de Controladores (API)**
   - Crear `UserController` con endpoints REST (GET, POST, PUT, DELETE).
   - Crear `InventoryController` para consulta, creación y actualización de stock.

5. **Validación y Pruebas**
   - Realizar pruebas unitarias para los servicios de Usuario e Inventario con JUnit y Mockito.
   - Verificar la integración con la base de datos MySQL.
