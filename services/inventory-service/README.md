# Inventory Service

This is the Inventory Service for the system. It handles stock management, reservations, and inventory history.

## Prerequisites
- Java 17
- Maven 3.8+
- PostgreSQL
- Docker & Docker Compose (Optional, for running with containers)

## Database Configuration
The service connects to a PostgreSQL database (`inventory_db`). It is designed to work both locally and within a Docker network. It uses environment variables with default values to seamlessly switch between environments:

- `DB_HOST` (default: `localhost`)
- `DB_PORT` (default: `5432`)
- `DB_NAME` (default: `inventory_db`)
- `DB_USERNAME` (default: `admin`)
- `DB_PASSWORD` (default: `admin`)

By default, the server runs on port **8082**.

## How to Build and Run Locally

1. **Build the project**
   ```bash
   mvn clean package
   ```

2. **Run the application**
   ```bash
   java -jar target/inventory-service-0.0.1-SNAPSHOT.jar
   ```

## Running with Docker

A `Dockerfile` is provided for running this service as a container.

1. **Build the Docker Image**
   ```bash
   docker build -t inventory-service .
   ```

2. **Run the Container**
   ```bash
   docker run -p 8082:8082 \
     -e DB_HOST=host.docker.internal \
     inventory-service
   ```
   *(Note: change `host.docker.internal` to your database's hostname if running within a docker network like `inventory-db`)*

## Health Check
The service exposes a standard health check endpoint at:
`GET /health` API that returns `200 OK` ("OK") to support health probes in container environments.
