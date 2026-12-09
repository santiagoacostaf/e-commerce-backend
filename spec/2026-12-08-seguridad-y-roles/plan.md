# Plan de Trabajo - Fase 6: Autenticación y Seguridad

1. **Configuración de Dependencias**
    - Añadir `spring-boot-starter-security` y `spring-security-test` al `pom.xml`.

2. **Modelo de Datos**
    - Actualizar `User.java` con campos `password` (String) y `role` (Enum o String).
    - Crear un script SQL para actualizar los usuarios existentes con contraseñas por defecto y roles.

3. **Lógica de Autenticación**
    - Implementar `CustomUserDetailsService` que cargue el usuario por `correo`.
    - Configurar un `PasswordEncoder` (BCrypt) como Bean.

4. **Configuración de Seguridad (`SecurityConfig`)**
    - Definir la cadena de filtros (`SecurityFilterChain`).
    - Configurar los permisos de los endpoints:
        - `GET /api/products/**`: Permitall (Anónimo).
        - `POST/PUT/DELETE /api/products/**`: Role ADMIN o VENDEDOR.
        - `GET /api/inventory/**`: Role ADMIN o VENDEDOR.
        - `POST /api/orders/**`: Role COMPRADOR o ADMIN.
        - `GET /api/users/**`: Role ADMIN.
    - Habilitar autenticación básica o por formulario.
    - Deshabilitar CSRF para facilitar pruebas iniciales con Postman (evaluar riesgo).

5. **Validación y Pruebas**
    - Crear `SecurityIntegrationTest` para verificar que:
        - Un usuario sin rol no puede crear productos.
        - Un comprador puede crear órdenes.
        - Un administrador puede hacer todo.
