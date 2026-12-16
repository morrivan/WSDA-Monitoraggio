# WSDA Monitoraggio — Vending Machine Monitoring Service

A small Jakarta EE (Servlet) REST service that keeps track of the health of a fleet of coffee vending machines. Machines send periodic *heartbeats*; machines that go silent are automatically flagged as faulty.

It is the monitoring companion of **[WSDA Project](https://github.com/morrivan/WSDA-Project)**, a Spring Boot application that manages users, purchases and maintenance. Built for the course *Web System Design and Architecture* (a.y. 2025/26), University of Palermo, taught by Prof. M. La Cascia.

## What it does

- Registers machines with their location and GPS coordinates
- Receives heartbeats and updates the last-seen timestamp
- Marks a machine as `FAULT` when no heartbeat arrives within **3 minutes**, and restores it to `ACTIVE` when the heartbeat comes back (the check runs at most once every 30 seconds, whenever the machine list is requested)
- Lets the main application change a machine's status (`ACTIVE`, `INACTIVE`, `SUSPENDED`, `FAULT`)
- Exposes everything as a JSON API, with CORS enabled

## Architecture

A layered design, deliberately free of frameworks:

```
Servlets (HTTP, JSON)  →  Service (business rules)  →  DAO (JDBC)  →  MySQL
```

```
src/main/java/com/ivanmorr/wsda_monitoraggio
├── servlets   HTTP endpoints
├── services   fault-detection and status rules
├── dao        JDBC data access
├── models     DistributorMonitoring + JsonSerializable
├── dto        ApiResponse (uniform JSON envelope)
├── filters    CorsFilter
└── utils      DatabaseConnection, JsonBuilder (hand-written JSON serialisation)
```

## API

Base path: `/api` (relative to the deployed context path).

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/monitoring/distributors` | List all machines (runs the fault check first) |
| `POST` | `/monitoring/distributors/register` | Register or update a machine. Form params: `distributorId`, `location`, `latitude`, `longitude` |
| `POST` | `/monitoring/heartbeat/{id}` | Record a heartbeat for a machine |
| `POST` | `/monitoring/distributors/activate/{id}?status=ACTIVE\|INACTIVE\|SUSPENDED\|FAULT` | Change a machine's status |
| `DELETE` | `/monitoring/distributors/remove/{id}` | Remove a machine |
| `GET` | `/test-connection` | Check the database connection |
| `GET` | `/test/faulty-distributors?minutes=N` | List machines with no heartbeat in the last *N* minutes |

Example:

```bash
curl -X POST http://localhost:8081/wsda_monitoraggio_war_exploded/api/monitoring/heartbeat/D001
```

## Tech stack

Java 21 · Jakarta Servlet 6.1 · JDBC · MySQL 8 · Maven (WAR)

## Getting started

### Prerequisites

- JDK 21
- A Jakarta EE 11 servlet container (e.g. Apache Tomcat 11)
- MySQL 8

### 1. Create the database

```bash
mysql -uroot -p < db/wsda_monitoraggio.sql
```

This creates the `wsda_monitoraggio` database with a few sample machines.

### 2. Configure the connection

Either export environment variables:

```bash
export DB_URL=jdbc:mysql://localhost:3306/wsda_monitoraggio
export DB_USER=root
export DB_PASSWORD=your-password
```

or copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties` and edit it (the file is ignored by git). Environment variables take precedence.

### 3. Build and deploy

```bash
./mvnw clean package
```

Deploy `target/wsda_monitoraggio-1.0-SNAPSHOT.war` to your servlet container. WSDA Project expects the service at
`http://localhost:8081/wsda_monitoraggio_war_exploded/api/monitoring` by default; you can change it with its `MONITORING_SERVICE_URL` variable.

Verify the setup with `GET /api/test-connection`.

## License

Released under the [MIT License](LICENSE).
