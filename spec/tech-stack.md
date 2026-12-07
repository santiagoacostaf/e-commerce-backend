# Tech Stack - E-Commerce Thomas

Este documento detalla las tecnologías y herramientas seleccionadas para el desarrollo del proyecto, orientadas a demostrar excelencia técnica.

## Core Backend & Arquitectura
- **Lenguaje:** Java 17 (LTS)
- **Framework Principal:** Spring Boot 3.x
- **Arquitectura:** Orientación a Microservicios (Separación clara de capas: Dominio, Servicios, Controladores).
- **Gestión de Dependencias:** Maven
- **API:** RESTful API con Spring Web

## Persistencia de Datos
- **Base de Datos:** MySQL
- **Conector de BD:** `mysql-connector-j` (Implementado para establecer conexión con el motor MySQL).
- **ORM:** Spring Data JPA (Hibernate)
- **Migraciones:** (Opcional) Flyway o Liquibase para control de versiones de BD.

## Calidad y Análisis Estático
- **Análisis de Código:** SonarLint / Checkstyle (para asegurar adherencia a estándares de codificación).
- **Pruebas Unitarias:** JUnit 5 y Mockito.
- **Cobertura de Código:** JaCoCo (Métrica de calidad para asegurar que la lógica de negocio esté probada).
- **Documentación de API:** Swagger/OpenAPI (Springdoc-openapi).

## Documentación y Metodología
- **Documentación del Proyecto:** Markdown (en carpeta `spec` y `README.md`).
- **Control de Versiones:** Git.

## Despliegue y Contenerización
- **Contenerización:** Docker (Dockerfile y Docker Compose para orquestar la aplicación y la base de datos MySQL).
