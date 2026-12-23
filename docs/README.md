# Banking Microservices — Products & Applications

Plataforma de microservicios bancarios orientada a la gestión del **catálogo de productos** (`products-service`) y el **ciclo de vida de solicitudes** (`applications-service`). Está construida con **Java 17**, **Spring Boot 4.x**, **Arquitectura Hexagonal (Ports & Adapters)**, **PostgreSQL** (bases de datos aisladas por servicio), **Flyway** y **RabbitMQ** (`3.13-management-alpine`), orquestada mediante **Docker Compose**.

---

## 1. Descripción de la Solución y Decisiones Técnicas

La solución desacopla el dominio del catálogo financiero del dominio de solicitudes de clientes en dos microservicios independientes que se comunican de forma síncrona (validación de elegibilidad/catálogo) y asíncrona (publicación y consumo idempotente de eventos de dominio).

### Principales decisiones y su porqué

| Decisión | Justificación |
| :--- | :--- |
| **Arquitectura Hexagonal (Ports & Adapters)** | Aísla las reglas de negocio (`domain` y `application.service`) de detalles de infraestructura (Spring Web, JPA, RabbitMQ), facilitando las pruebas unitarias con Mockito y el reemplazo futuro de adaptadores. |
| **Bases de datos aisladas por servicio (Database per Service)** | `postgres-products` (`5433`) y `postgres-applications` (`5434`) garantizan bajo acoplamiento, despliegues independientes y evitan consultas SQL cruzadas entre dominios. |
| **Flyway para migraciones** | Versiona el esquema SQL de forma reproducible y automática en cada arranque en limpio, evitando diferencias entre entornos. |
| **RabbitMQ (`3.13-management-alpine`) en lugar de Kafka** | Para dos microservicios y un volumen moderado de eventos de dominio, RabbitMQ ofrece menor huella de memoria, configuración más simple con exchanges/colas explícitas, consola de gestión web incluida (`15672`) y facilidad para probar en local con Docker Compose. |
| **Idempotencia en consumo de eventos** | El servicio de solicitudes registra los eventos procesados (`processed_event`) para evitar duplicidad de efectos ante reintentos o entregas repetidas del broker. |
| **Spring Boot 4.x + Java 17** | Se mantiene Spring Boot 4.x por pragmatismo y alineación con la base actual del proyecto, sobre Java 17 LTS y Maven Wrapper (`./mvnw`) para asegurar compilación reproducible sin depender de una instalación global de Maven. |
| **Parametrización con `.env` / `.env.example`** | Evita credenciales hardcodeadas en `docker-compose.yml` y estandariza la configuración entre entornos. |

---

## 2. Requisitos Previos

* **Docker Desktop / Docker Engine** `24+` y **Docker Compose v2** (`docker compose`).
* **Git** para clonar el repositorio.
* **Opcional (solo si compilas o ejecutas pruebas fuera de Docker):**
  * **Java 17 (JDK 17)** configurado en `JAVA_HOME`.
  * No se requiere Maven instalado globalmente; cada servicio incluye `./mvnw`.
* **Cliente HTTP** (`curl`, Postman o Insomnia) para probar los endpoints.

---

## 3. Pasos de Instalación (Comando por Comando)

1. **Clonar el repositorio y ubicarse en la raíz:**
   ```bash
   git clone <url-del-repositorio> bank-microservices
   cd bank-microservices
   ```

2. **Crear el archivo de variables de entorno a partir de la plantilla:**
   ```bash
   cp .env.example .env
   ```
   *(Verifica que el archivo se llame exactamente `.env` y no `.env.txt` en Windows. Ajusta valores si lo deseas.)*

3. **Levantar todo el stack en limpio (construcción y recreación):**
   ```bash
   docker compose --env-file .env up -d --build --force-recreate
   ```

4. **Verificar que todos los contenedores estén arriba y sanos:**
   ```bash
   docker compose --env-file .env ps
   ```

5. **Validar los healthchecks HTTP:**
   ```bash
   curl -s http://localhost:8081/actuator/health
   curl -s http://localhost:8082/actuator/health
   ```

6. **Detener el entorno y limpiar volúmenes (cuando termines):**
   ```bash
   docker compose --env-file .env down -v --remove-orphans
   ```

### Variables de Entorno (`.env.example`)

| Variable | Descripción |
| :--- | :--- |
| `PRODUCTS_SERVICE_PORT` | Puerto HTTP expuesto por `products-service` (por defecto `8081`). |
| `PRODUCTS_DB_NAME` | Nombre de la base de datos de `products-service`. |
| `PRODUCTS_DB_USER` | Usuario de PostgreSQL para `products-service`. |
| `PRODUCTS_DB_PASSWORD` | Contraseña de PostgreSQL para `products-service`. |
| `APPLICATIONS_SERVICE_PORT` | Puerto HTTP expuesto por `applications-service` (por defecto `8082`). |
| `APPLICATIONS_DB_NAME` | Nombre de la base de datos de `applications-service`. |
| `APPLICATIONS_DB_USER` | Usuario de PostgreSQL para `applications-service`. |
| `APPLICATIONS_DB_PASSWORD` | Contraseña de PostgreSQL para `applications-service`. |
| `RABBITMQ_HOST` | Host del broker RabbitMQ dentro de la red Docker (`rabbitmq`). |
| `RABBITMQ_PORT` | Puerto AMQP del broker (`5672`). |
| `RABBITMQ_EXCHANGE` | Nombre del exchange usado para eventos de dominio. |
| `RABBITMQ_USER` | Usuario del broker RabbitMQ. |
| `RABBITMQ_PASSWORD` | Contraseña del broker RabbitMQ. |

---

## 4. Direcciones y Puertos

| Servicio | URL / Dirección | Puerto Host | Puerto Contenedor | Notas |
| :--- | :--- | :---: | :---: | :--- |
| `products-service` | `http://localhost:8081` | `8081` | `8081` | API REST `/api/v1/products` y `/actuator/health` |
| `applications-service` | `http://localhost:8082` | `8082` | `8082` | API REST `/api/v1/applications` y `/actuator/health` |
| `postgres-products` | `localhost:5433` | `5433` | `5432` | BD aislada del catálogo |
| `postgres-applications` | `localhost:5434` | `5434` | `5432` | BD aislada de solicitudes |
| `rabbitmq` (AMQP) | `localhost:5672` | `5672` | `5672` | Mensajería entre microservicios |
| `rabbitmq` (UI) | `http://localhost:15672` | `15672` | `15672` | Consola web (credenciales `RABBITMQ_USER` / `RABBITMQ_PASSWORD` de `.env`) |

> *Nota:* En esta versión no se incluye frontend, Swagger UI ni capa de autenticación/seguridad con usuarios de prueba de API.

---

## 5. Cómo Correr las Pruebas Automáticas

Las pruebas unitarias están construidas con **JUnit 5** y **Mockito**. Puedes ejecutarlas desde la carpeta de cada microservicio usando Maven Wrapper:

```bash
# Pruebas de products-service
cd products-service
./mvnw test

# Pruebas de applications-service
cd ../applications-service
./mvnw test
```

En Windows PowerShell o CMD puedes usar `mvnw.cmd test`.

---

## 6. Ejemplos de Uso de la API (`curl`)

### `products-service` (`http://localhost:8081`)

* **Registrar un producto (`POST /api/v1/products`):**
  ```bash
  curl -i -X POST http://localhost:8081/api/v1/products \
    -H "Content-Type: application/json" \
    -d '{
      "code": "CTA-001",
      "name": "Cuenta Ahorros Tradicional",
      "type": "SAVINGS_ACCOUNT",
      "description": "Cuenta de ahorros en pesos",
      "annualInterestRate": 4.5,
      "minOpeningAmount": 50000,
      "currency": "COP"
    }'
  ```

* **Consultar un producto por código (`GET /api/v1/products/{code}`):**
  ```bash
  curl -i http://localhost:8081/api/v1/products/CTA-001
  ```

* **Listar productos con filtros y paginación:**
  ```bash
  curl -i "http://localhost:8081/api/v1/products?type=SAVINGS_ACCOUNT&status=ACTIVE&minRate=0&maxRate=10&page=0&size=10"
  ```

* **Actualizar un producto (`PUT /api/v1/products/{code}`):**
  ```bash
  curl -i -X PUT http://localhost:8081/api/v1/products/CTA-001 \
    -H "Content-Type: application/json" \
    -d '{
      "code": "CTA-001",
      "name": "Cuenta Ahorros Plus",
      "type": "SAVINGS_ACCOUNT",
      "description": "Actualizada",
      "annualInterestRate": 5.2,
      "minOpeningAmount": 100000,
      "currency": "COP"
    }'
  ```

* **Desactivar un producto (`PATCH /api/v1/products/{code}/deactivate`):**
  ```bash
  curl -i -X PATCH http://localhost:8081/api/v1/products/CTA-001/deactivate
  ```

### `applications-service` (`http://localhost:8082`)

* **Registrar una solicitud (`POST /api/v1/applications`):**
  ```bash
  curl -i -X POST http://localhost:8082/api/v1/applications \
    -H "Content-Type: application/json" \
    -d '{
      "customerDocument": "1001234567",
      "productCode": "CTA-001",
      "initialAmount": 250000,
      "currency": "COP"
    }'
  ```

* **Listar todas las solicitudes (`GET /api/v1/applications`):**
  ```bash
  curl -i http://localhost:8082/api/v1/applications
  ```

* **Consultar solicitudes por documento del cliente:**
  ```bash
  curl -i "http://localhost:8082/api/v1/applications?customerDocument=1001234567"
  ```

* **Consultar solicitud por ID (`GET /api/v1/applications/{id}`):**
  ```bash
  curl -i http://localhost:8082/api/v1/applications/<id>
  ```

* **Aprobar una solicitud pendiente (`PATCH /api/v1/applications/{id}/approve`):**
  ```bash
  curl -i -X PATCH http://localhost:8082/api/v1/applications/<id>/approve
  ```

* **Healthchecks (`GET /actuator/health`):**
  ```bash
  curl -s http://localhost:8081/actuator/health
  curl -s http://localhost:8082/actuator/health
  ```

---

## 7. Puntos Adicionales Implementados

* **Arquitectura Hexagonal estricta** con separación clara de puertos de entrada (`port/in`), puertos de salida (`port/out`) y cableado explícito (`HexagonalWiringConfig`).
* **Bases de datos PostgreSQL aisladas** por microservicio con migraciones versionadas en **Flyway**.
* **Mensajería asíncrona con RabbitMQ** y control de **idempotencia** en el consumidor (`processed_event`).
* **Resiliencia y manejo estructurado de errores** en ambos microservicios.
* **Parametrización externa completa** mediante `.env.example` y `docker-compose.yml`.
* **Validación de instalación en limpio** clonando el repositorio en un directorio aislado y levantando todo desde cero con Docker Compose.
* **Frontend en Angular http://localhost:4200
* **Módulo de autenticación y seguridad (Spring Security y JWT) independiente con manejo de usuarios y roles (no integrado con los microservicios)
* **Documentación de la API con OpenAPI/Swagger en `products-service`. Swagger UI: http://localhost:8081/swagger-ui.html OpenAPI JSON: http://localhost:8081/v3/api-docs

---

## 8. Supuestos y Mejoras Futuras

### Supuestos tomados
* La moneda base de operación de los ejemplos y validaciones es `COP`.
* La comunicación entre microservicios se ejecuta dentro de la red interna de Docker Compose (`rabbitmq`, `products-service`, etc.), exponiendo únicamente los puertos necesarios hacia el host.
* Las credenciales en `.env.example` son exclusivamente para desarrollo y pruebas locales.

### Qué mejoraría con más tiempo
* Incorporar documentación **OpenAPI / Swagger UI** en ambos microservicios y una colección de Postman versionada en el repositorio.
* Agregar seguridad con **Spring Security + OAuth2/JWT** y roles diferenciados para administración de catálogo y gestión de solicitudes.
* Añadir **pruebas de integración con Testcontainers** (PostgreSQL + RabbitMQ) y un pipeline de **CI/CD** (GitHub Actions).
* Implementar observabilidad completa: trazabilidad distribuida (OpenTelemetry), métricas con Prometheus/Grafana y logs estructurados en JSON.
* Evaluar el patrón **Transactional Outbox** en `products-service` para garantizar publicación atómica entre BD y RabbitMQ ante caídas del broker.

---

## Diagramas de Referencia

### Arquitectura General y Hexagonal

```mermaid
flowchart LR
    Client["Cliente / API Consumer"]

    subgraph Products["products-service (:8081)"]
        P_IN["Adapter In (REST / Actuator)"]
        P_APP["Application Ports & UseCases"]
        P_DOM["Domain (Products)"]
        P_OUT_DB["Adapter Out (JPA / Flyway)"]
        P_OUT_MQ["Adapter Out (AMQP Publisher)"]
        P_IN --> P_APP --> P_DOM
        P_APP --> P_OUT_DB
        P_APP --> P_OUT_MQ
    end

    subgraph Applications["applications-service (:8082)"]
        A_IN_WEB["Adapter In (REST / Actuator)"]
        A_IN_MQ["Adapter In (RabbitMQ Listener)"]
        A_APP["Application Ports & UseCases"]
        A_DOM["Domain (Applications)"]
        A_OUT_DB["Adapter Out (JPA / Flyway)"]
        A_OUT_CAT["Adapter Out (Catalog Client)"]
        A_IN_WEB --> A_APP
        A_IN_MQ --> A_APP
        A_APP --> A_DOM
        A_APP --> A_OUT_DB
        A_APP --> A_OUT_CAT
    end

    DB_P[("PostgreSQL\nproducts (:5433)")]
    DB_A[("PostgreSQL\napplications (:5434)")]
    MQ[("RabbitMQ\n(:5672 / :15672)")]

    Client -->|HTTP| P_IN
    Client -->|HTTP| A_IN_WEB
    P_OUT_DB --> DB_P
    A_OUT_DB --> DB_A
    A_OUT_CAT -.->|Consulta catálogo| P_IN
    P_OUT_MQ -->|Eventos| MQ
    MQ -->|Consumo| A_IN_MQ
```

### Flujo de Secuencia (Solicitud + Evento)

```mermaid
sequenceDiagram
    autonumber
    actor Cliente
    participant AppAPI as applications-service
    participant ProdAPI as products-service
    participant DB_A as postgres-applications
    participant MQ as RabbitMQ

    Cliente->>AppAPI: POST /api/v1/applications
    AppAPI->>ProdAPI: Verificar producto / elegibilidad
    ProdAPI-->>AppAPI: 200 OK (producto activo y límites)
    AppAPI->>DB_A: Guardar solicitud (Flyway schema)
    DB_A-->>AppAPI: OK
    AppAPI-->>Cliente: 201 Created

    Note over ProdAPI,MQ: Flujo asíncrono de eventos de catálogo
    ProdAPI->>MQ: Publicar evento de producto (exchange)
    MQ-->>AppAPI: Entregar evento al consumer
    AppAPI->>DB_A: Verificar / registrar processed_event (idempotencia)
    DB_A-->>AppAPI: OK
```

---

## Troubleshooting (Aprendizajes de Instalación en Limpio)

* **Colisión de puertos (`Bind for 0.0.0.0:5434 failed`):** detener stacks previos (`docker compose down -v --remove-orphans`) o liberar el puerto ocupado antes de levantar el entorno limpio.
* **Variables `WARN[0000] ... not set`:** confirmar que `.env` exista en la raíz del proyecto (sin doble extensión `.env.txt`) y ejecutar Compose con `--env-file .env`.
* **`.gitignore` y puertos hexagonales:** mantener `/out/` anclado a la raíz (no `out/` sin barra) para no excluir por accidente paquetes como `application.port.out`.
* **RabbitMQ `eacces` en `/var/lib/rabbitmq/.erlang.cookie`:** en entornos Docker Desktop/WSL2 donde el montaje de volumen sobre `/var/lib/rabbitmq` colisiona con los permisos de `.erlang.cookie`, revisar el volumen/cookie y recrear los contenedores en limpio.