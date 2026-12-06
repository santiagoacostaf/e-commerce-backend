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
- Base de datos configurable desde `application.yaml` debe ser mysql 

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


Casos especiales de funcionamiento
a) Dado un rango de tiempo parametrizado todas las ordenes realizadas tendrán un descuento de 10%
b) De seleccionarse la función de pedido aleatorio, se debe brindar un descuento del 50 % (los descuentos solo aplicaran si la orden queda registrada dentro del rango de tiempo definido)
c) De ser un cliente frecuente se le otorgará un descuento adicional del 5%