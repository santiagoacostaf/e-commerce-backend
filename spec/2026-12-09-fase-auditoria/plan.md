# Plan de Trabajo - Fase 7: Fase Auditoría

## Tareas

1. **Infraestructura de Auditoría**
    - Crear la clase `AuditableEntity` en el paquete `model`.
    - Implementar `JpaConfig` o actualizar la configuración para incluir `@EnableJpaAuditing`.
    - Implementar la clase `AuditorAwareImpl` para obtener el usuario actual desde Spring Security.

2. **Refactorización de Modelos**
    - Hacer que `Product`, `Inventory` y `User` extiendan de `AuditableEntity`.
    - Modificar la entidad `Product` para añadir la relación `@ManyToOne` con `User` (vendedor).

3. **Lógica de Negocio**
    - Actualizar `ProductService` para asignar el usuario autenticado al crear un nuevo producto.
    - Validar que el usuario que crea el producto tenga el rol adecuado.

4. **Persistencia**
    - Asegurar que las tablas en la base de datos se actualicen (vía Hibernate auto-ddl o scripts manuales si aplica) para incluir los campos de auditoría:
        - `created_at`
        - `updated_at`
        - `created_by`
        - `last_modified_by`
        - `vendedor_id` (en `products`)

5. **Pruebas**
    - Crear tests unitarios para verificar que los campos de auditoría se llenan correctamente.
    - Crear tests de integración que validen que, al realizar un CRUD con un usuario autenticado, los campos de "creado por" reflejan el usuario correcto.
