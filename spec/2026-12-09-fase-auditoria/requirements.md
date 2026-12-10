# Requerimientos - Fase 7: Fase Auditoría

## Contexto
El sistema requiere un mecanismo para rastrear quién y cuándo se realizan cambios en las entidades críticas del negocio (Productos, Inventarios y Usuarios). Esto es fundamental para la trazabilidad, seguridad y resolución de conflictos.

## Alcance
- Implementación de una infraestructura de auditoría basada en JPA.
- Registro automático de:
    - Fecha de creación (`createdAt`).
    - Fecha de última modificación (`updatedAt`).
    - Usuario que creó el registro (`createdBy`).
    - Usuario que modificó el registro (`lastModifiedBy`).
- Aplicación de auditoría en los módulos de:
    - Productos.
    - Inventarios.
    - Usuarios.
- Asociación explícita del modelo `Product` con un usuario creador que debe poseer el rol `VENDEDOR`.

## Decisiones Técnicas
- **AuditableEntity**: Uso de una clase base `@MappedSuperclass` con anotaciones `@CreatedDate`, `@LastModifiedDate`, `@CreatedBy` y `@LastModifiedBy`.
- **Spring Data JPA Auditing**: Activación mediante `@EnableJpaAuditing`.
- **AuditorAware**: Implementación de `AuditorAware<String>` (o `AuditorAware<User>`) que extraiga el usuario del `SecurityContextHolder`.
- **Relación Product-Vendedor**: Se añadirá un campo `vendedor` en `Product` mapeado a la entidad `User`.

## Restricciones
- Solo usuarios con `ROLE_VENDEDOR` o `ROLE_ADMIN` pueden ser asociados como creadores de productos.
- Las fechas deben ser gestionadas automáticamente por el framework (no manualmente).
