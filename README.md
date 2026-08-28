# E-Commerce Microservices System

portfolio project: an order-processing system split across six independently
deployable Spring Boot services, communicating both synchronously (REST through a
gateway) and asynchronously (Kafka), secured end-to-end with Spring Security and JWT,
with service discovery instead of hardcoded addresses.

## Architecture

```
Client -> API Gateway (validates JWT, routes via Eureka) -> Auth Service    -> MySQL (auth_db)
                                                            -> Order Service  -> MySQL (order_db)
                                                                   |
                                                                   v publishes OrderCreatedEvent
                                                                 Kafka
                                                              +----+----+
                                                              v         v
                                                   Inventory Service   Notification Service
                                                      -> MySQL              -> logs confirmation
                                                      (inventory_db)
                                                      -> Redis (cache)

                                            Discovery Service (Eureka)
                                            every service above registers here on startup
```

## Tech stack

| Technology | Where it's used | Why |
|---|---|---|
| Spring Boot | Every service | The framework each service runs on |
| Spring Cloud Gateway | `api-gateway` | Single entry point, routes requests, runs the JWT check |
| Eureka (Spring Cloud Netflix) | `discovery-service` + every other service | Service discovery - no hardcoded IPs/ports |
| Spring Security + JWT | `auth-service`, `api-gateway` | Stateless authentication across services |
| Spring Data JPA + Hibernate | `auth-service`, `order-service`, `inventory-service` | ORM - Java objects to MySQL tables |
| MySQL | Same three services | One database per service - no service reaches into another's tables |
| Kafka | `order-service` (producer), `inventory-service` + `notification-service` (consumers) | Asynchronous, decoupled communication |
| Redis | `inventory-service` (caching), `auth-service` + `api-gateway` (JWT blacklist) | Two different real-world Redis use cases, see below |

## Where Redis fits 

**1. Caching (`inventory-service`)** - `StockService.getStockByProductName()` is marked
`@Cacheable`. The first call for a given product hits MySQL and logs "Cache MISS"; every
call after that is answered directly from Redis without touching the database at all,
until `@CacheEvict` clears that entry (which happens automatically whenever stock changes
via an order). Call `GET /api/v1/stock/Laptop` twice in a row and watch the console - the
log line only appears once.

**2. Session-like state for a stateless system (`auth-service` + `api-gateway`)** - JWTs
are stateless by design: the server doesn't store them, so there's normally no way to
"cancel" one before it naturally expires. `POST /api/v1/auth/logout` stores the token in
Redis with a TTL matching its remaining lifetime. The gateway checks this same blacklist
on every request before trusting an otherwise-valid token.

```
docker compose up -d
```
Starts MySQL (auto-creates `order_db`, `inventory_db`, `auth_db`), Zookeeper, Kafka, and Redis.

Each is a fully independent Spring Boot app - 

1. `discovery-service` -> port **8761** - start this first, everything else registers with it
2. `api-gateway` -> port **8080** - the only port your client/Postman should ever call
3. `auth-service` -> port 8084
4. `order-service` -> port 8081
5. `inventory-service` -> port 8082
6. `notification-service` -> port 8083
