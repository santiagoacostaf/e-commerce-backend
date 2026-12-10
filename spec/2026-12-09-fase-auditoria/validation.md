# Validación - Fase 7: Fase Auditoría

## Criterios de Aceptación

### 1. Funcionalidad de Auditoría
- [x] Al crear un `Product`, `Inventory` o `User`, los campos `created_at` y `created_by` deben completarse automáticamente en la base de datos.
- [x] Al actualizar cualquiera de estas entidades, `updated_at` y `last_modified_by` deben reflejar el cambio.
- [x] El campo `created_by` debe contener el correo electrónico del usuario autenticado en Spring Security.

### 2. Relación Producto-Vendedor
- [x] Cada nuevo producto debe estar asociado obligatoriamente a un `User`.
- [x] El sistema debe impedir la creación de un producto si el usuario autenticado no tiene el rol `VENDEDOR` (o `ADMIN`).
- [x] La respuesta de la API de productos debe incluir información (al menos el ID o correo) del vendedor asociado.

### 3. Calidad de Código y Cobertura
- [x] El código debe compilar sin errores.
- [x] Los nuevos tests deben pasar con éxito.
- [x] La cobertura de JaCoCo en las clases modificadas (`ProductService`, `InventoryService`, `UserService`) debe mantenerse por encima del 80%.

## Pruebas de Verificación
1. **Prueba Manual (Postman)**:
    - Autenticarse como `vendedor@ecommerce.com`.
    - Crear un producto.
    - Verificar en la base de datos que `vendedor_id` sea el del usuario actual y que `created_by` sea `vendedor@ecommerce.com`.
2. **Prueba de Seguridad**:
    - Intentar crear un producto con un usuario `COMPRADOR`.
    - Verificar que el sistema deniegue la acción o falle la validación de negocio.
