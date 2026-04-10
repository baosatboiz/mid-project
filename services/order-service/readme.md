# Order Service

Order Service manages the current order lifecycle implementation. It supports creating orders, updating order status, compensating orders, and querying orders by `orderId` or `userId`.

## Current functionality

- Create a new order at `POST /api/v1/orders`
- Update order status at `PATCH /api/v1/orders/{id}/status`
- Compensate an order at `POST /api/v1/orders/{id}/compensation`
- List orders by user at `GET /api/v1/orders/user/{userId}`
- Get order details at `GET /api/v1/orders/{id}`
- Health check at `GET /health`

## Requirements

- Java 17
- Maven 3.8+ or the Maven Wrapper included in this module
- A running PostgreSQL instance

## Environment variables

The service reads database configuration from `services/order-service/src/main/resources/application.properties` with these defaults:

| Variable | Description | Default |
|---|---|---|
| `DB_HOST` | PostgreSQL host | `localhost` |
| `DB_PORT` | PostgreSQL port | `5432` |
| `DB_NAME` | Order service database name | `order_db` |
| `DB_USERNAME` | PostgreSQL username | `admin` |
| `DB_PASSWORD` | PostgreSQL password | `admin` |

Note: this service reads `DB_USERNAME`, not `DB_USER`.

## Run locally

1. Create the `order_db` database.

```sql
CREATE DATABASE order_db;
```

You can also reuse the root-level `init-db.sql` script if you want to create the shared databases together.

2. Set environment variables if you do not want to use the defaults.

```powershell
$env:DB_HOST="localhost"
$env:DB_PORT="5432"
$env:DB_NAME="order_db"
$env:DB_USERNAME="admin"
$env:DB_PASSWORD="admin"
```

3. Start the service from `services/order-service`.

```bash
./mvnw spring-boot:run
```

On Windows PowerShell you can run:

```powershell
.\mvnw.cmd spring-boot:run
```

If Maven is installed globally, this also works:

```bash
mvn spring-boot:run
```

The service runs on port `8083` by default.

## Build and run the JAR

```bash
./mvnw clean package
java -jar target/order-service-0.0.1-SNAPSHOT.jar
```

## Quick check

```bash
curl http://localhost:8083/health
```

Expected result:

```text
ok
```

## Run tests

```bash
./mvnw test
```

## Current implementation notes

- The service now has its own `Dockerfile` at `services/order-service/Dockerfile`.
- The service is now declared in `docker-compose.yml` with PostgreSQL connection settings for the Compose network.
- This README and the OpenAPI spec follow the current code implementation, not older analysis documents that describe a future design.
