# 🏦 Microservicios Bancarios Devsu

![Bank Logo](https://img.shields.io/badge/Architecture-Microservices-blue)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.4.x-brightgreen)
![Java 11](https://img.shields.io/badge/Java-11-orange)

Este repositorio contiene la solución _backend_ para la gestión bancaria, implementada como una arquitectura de **Microservicios** en **Spring Boot**. El proyecto se centra en la correcta segregación de responsabilidades y la implementación de lógica de negocio clave (F3: Saldo, F4: Reportes) y **comunicación asíncrona** entre servicios.

## 🌟 Arquitectura y Servicios

La solución está dividida en dos servicios que se comunican mediante llamadas REST/HTTP, utilizando **`RestTemplate`** y **`CompletableFuture`** para manejar la latencia de red de forma asíncrona.

| Microservicio | Responsabilidad Principal                                                                 | Base de Datos   | Puerto por Defecto |
| :------------ | :---------------------------------------------------------------------------------------- | :-------------- | :----------------- |
| **`client`**  | Gestión de **Personas y Clientes** (CRUD completo).                                       | H2 (En Memoria) | `8081`             |
| **`account`** | Gestión de **Cuentas y Transacciones**, **Validación de Saldo (F3)** y **Reportes (F4)**. | H2 (En Memoria) | `8080`             |

---

## 🚀 Funcionalidades Clave Implementadas

| Requisito                  | Descripción de la Funcionalidad                                                                                | Implementación Técnica                                                                                                                                    |
| :------------------------- | :------------------------------------------------------------------------------------------------------------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **F3: Saldo Insuficiente** | Validación estricta en el servicio de Transacciones para evitar débitos que resulten en saldos negativos.      | Excepción `InsufficientBalanceException` (retorna **`400 Bad Request`**).                                                                                 |
| **F4: Reportes**           | Generación de **Estado de Cuenta** por cliente y rango de fechas.                                              | **`TransactionService`** consolida datos de la DB local + nombre del cliente obtenido **asíncronamente** del `client`.                                    |
| **Integridad Referencial** | Validación obligatoria de que el `clientId` exista en el servicio de Clientes antes de crear una nueva cuenta. | **`AccountService`** utiliza **`RestTemplate`** envuelto en **`CompletableFuture`** (retorna **`404 Not Found`** si el cliente no existe).                |
| **Manejo de Errores**      | Respuestas consistentes y estandarizadas para errores de validación y recursos no encontrados.                 | Uso de **`@ControllerAdvice`** para manejar `ResourceNotFoundException` (`404`), `InsufficientBalanceException` (`400`), y errores de parámetros (`400`). |

---

## 🛠️ Tecnologías

- **Lenguaje:** Java 11
- **Framework:** Spring Boot 2.4.x
- **Persistencia:** Spring Data JPA con H2 Database
- **Comunicación Inter-Servicio:** `RestTemplate` y `CompletableFuture`
- **API / Documentación:** OpenAPI 3 / Swagger UI (`springdoc-openapi-ui`)
- **Utilidades:** Lombok (`@Slf4j`, `@Data`), SLF4J (Logback)

---

## ⚙️ Configuración y Ejecución

### 1. Requisitos

- Java 11+
- Maven 3.x

### 2. Pasos para Iniciar

Debes iniciar ambos microservicios en terminales separadas:

```bash
# Terminal 1: Iniciar Servicio de Clientes (Puerto 8081)
cd client
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"

# Terminal 2: Iniciar Servicio de Cuentas/Transacciones (Puerto 8080)
cd account
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8080"
```
