# E-Commerce Thomas

Servicio backend de e-commerce desarrollado con **Spring Boot** y **Java 17**.  
El objetivo del proyecto es proporcionar una API para gestionar productos, inventarios y órdenes dentro de una plataforma de comercio electrónico.

## Descripción

Este proyecto permite administrar las operaciones principales de un sistema de e-commerce, incluyendo:

- Gestión de productos.
- Control de inventario.
- Creación y administración de órdenes de compra.
- Gestión de usuarios.

La aplicación está pensada como un servicio backend que puede ser consumido por aplicaciones web, móviles u otros servicios mediante una API REST.

## Tecnologías utilizadas

- Java 17
- Spring Boot
- Maven
- Spring Web
- Spring Data JPA
- Base de datos configurable desde `application.yaml` debe ser MySQL.
- Conector MySQL (`mysql-connector-j`) para la persistencia.

## Configuración de la Base de Datos

Para que la aplicación se conecte correctamente a la base de datos local, siga estos pasos:

### 1. Crear el esquema
Ejecute el siguiente comando en su cliente de MySQL o terminal para crear la base de datos necesaria:

```sql
CREATE DATABASE e_commerce_db;
```

### 2. Variables de Entorno
La aplicación utiliza variables de entorno para gestionar las credenciales de forma segura. Asegúrese de configurar las siguientes variables en su sistema o entorno de ejecución:

| Variable | Descripción | Valor sugerido |
| :--- | :--- | :--- |
| `local_user` | Usuario de la base de datos MySQL. | `su_usuario` |
| `local_password` | Contraseña del usuario MySQL. | `su_contraseña` |

### 3. Verificación
La aplicación utiliza la siguiente URL de conexión por defecto:
`jdbc:mysql://localhost:3306/e_commerce_db`

Asegúrese de que el servicio de MySQL esté corriendo en el puerto `3306` antes de iniciar la aplicación.

## Funcionalidades principales

### Productos

Permite gestionar la información de los productos disponibles en la tienda.

Funcionalidades esperadas:

- Crear productos.
- Consultar productos.
- Actualizar información de productos.
- Eliminar productos.
- Buscar productos por identificador o criterios específicos.

Ejemplo de información de un producto:

{ nombre: "manzana",
  descripción: "fruta",
  precio: 8000
}

Ejemplo de información del inventario:
{
    producto: manzana
    cantidad: 1000 
}

Ejemplo de información de ordenes:
{
  producto: manzana
  cantidad: 2
  usuario: usuario
}

ejemplo de información de usuarios:
{
  nombre: "Pepito Perez"
  correo: "perez@gmail.com"
}

### Reportes

Se deben aprovisionar una serie de reportes:
i. Productos activos
ii. Top 5 de lo más vendido
iii. Top 5 de los clientes frecuentes

Casos especiales de funcionamiento
a) Dado un rango de tiempo parametrizado todas las ordenes realizadas tendrán un descuento de 10%
b) De seleccionarse la función de pedido aleatorio, se debe brindar un descuento del 50 % (los descuentos solo aplicaran si la orden queda registrada dentro del rango de tiempo definido)
c) De ser un cliente frecuente se le otorgará un descuento adicional del 5%