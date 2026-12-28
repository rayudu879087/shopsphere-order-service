# Order service

Spring Boot service for customer orders. The order row is the record of truth in Aurora, through RDS Proxy. Flyway owns the table. After the row is committed, the service publishes an Avro `OrderEvent` to the MSK topic `shopsphere.orders`. The Glue Schema Registry holds that Avro contract. Clients authenticate to MSK with IAM. There is no Kafka password.

Tests leave Kafka disabled and still exercise the HTTP API and the Flyway migration. The deployed chart sets `KAFKA_ENABLED=true` and mounts the broker list from Secrets Manager.

## API

The gateway exposes `/api/orders` and rewrites it to these paths.

- `POST /api/v1/orders`
- `GET /api/v1/orders`
- `GET /api/v1/orders/{id}`
- `PUT /api/v1/orders/{id}/status`

## Run

```bash
mvn test
mvn spring-boot:run
```
