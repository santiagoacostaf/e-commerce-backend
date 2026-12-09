# Criterios de Validación - Fase 6: Autenticación y Seguridad

## Funcionalidad de Acceso
- [x] Los usuarios no autenticados pueden ver la lista de productos (`GET /api/products`).
- [x] Los usuarios no autenticados reciben `401 Unauthorized` al intentar crear una orden o modificar un producto.
- [x] Un usuario con rol `COMPRADOR` puede crear una orden exitosamente.
- [x] Un usuario con rol `VENDEDOR` puede actualizar el stock de un producto.
- [x] Un usuario con rol `ADMIN` puede acceder a la lista de todos los usuarios.

## Calidad de Código y Seguridad
- [x] Las contraseñas en la base de datos están cifradas (no texto plano).
- [x] El sistema utiliza `BCryptPasswordEncoder`.
- [x] No hay credenciales "hardcoded" en el código fuente.
- [x] La configuración de seguridad es centralizada en una clase `@Configuration`.

## Pruebas
- [x] Se crearon tests para los nuevos servicios.
- [x] Todos los tests de las fases anteriores siguen pasando (regresión).
