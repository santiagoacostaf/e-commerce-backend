# Requerimientos - Fase 2: Usuarios e Inventario

## Alcance
Implementar la gestión completa de usuarios (CRUD) y el control de inventario como una entidad separada, asegurando la integridad de los datos y la conexión entre productos y su stock.

## Decisiones Técnicas
- **Entidad User**: Se limitará a `id`, `nombre`, `apellidos` y `correo`. Se implementan endpoints para crear, leer, actualizar y eliminar usuarios.
- **Entidad Inventory**: Se manejará como una tabla separada para permitir una gestión de stock más flexible y desacoplada de la información básica del producto. Se permite la creación manual de registros de inventario y la actualización parcial de la cantidad.
- **Relación**: `Inventory` tendrá una relación `OneToOne` con `Product`.
- **Lógica de Negocio**: Al crear un producto, se debe inicializar su entrada en la tabla de inventario.

## Contexto
Esta fase es crítica para habilitar la Fase 3 (Órdenes), ya que las órdenes requieren tanto un usuario que las realice como la verificación de stock disponible en el inventario.
