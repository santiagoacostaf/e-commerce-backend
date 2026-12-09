# Requerimientos - Fase 6: Autenticación y Seguridad

## Alcance
Implementar una capa de seguridad robusta utilizando Spring Security para proteger los recursos del e-commerce, permitiendo el acceso basado en roles y asegurando la integridad de las contraseñas.

## Roles Definidos
- **ANÓNIMO**: Puede listar y ver detalles de productos.
- **COMPRADOR**: Puede ver productos, gestionar su propio perfil y realizar órdenes de compra.
- **VENDEDOR**: Puede gestionar el catálogo de productos y el inventario.
- **ADMIN**: Acceso total a todos los endpoints del sistema, incluyendo gestión de usuarios.

## Decisiones Técnicas
- **Spring Security**: Uso de la configuración basada en componentes para definir la cadena de filtros de seguridad.
- **BCrypt**: Algoritmo de hashing para el almacenamiento seguro de contraseñas.
- **Autenticación en Base de Datos**: Implementación de `UserDetailsService` para validar credenciales contra la tabla `users`.
- **RBAC (Role-Based Access Control)**: Uso de expresiones `hasRole()` en la configuración de seguridad.
- **Stateless/Stateful**: Por simplicidad inicial (siguiendo la guía de Spring), se usará autenticación basada en formulario/sesión, pero se dejará preparado para transicionar a JWT si se requiere en el futuro.

## Contexto
Actualmente, todos los endpoints de la API son públicos. Esta fase es crítica para prevenir accesos no autorizados a la gestión de inventario y asegurar que solo los clientes registrados puedan comprar.
