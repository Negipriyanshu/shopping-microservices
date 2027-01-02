# Shopping Microservices

A Spring Boot microservices project (`Spring Boot 4.2.1`, `Java 17`) with separate services and databases for products, orders, and inventory.

## Architecture

```mermaid
flowchart LR
    Client["Client (REST / Postman / curl)"]
    DS["discovery-server\nEureka (:8761)"]

    Client -->|"HTTP :8083"| PS["product-service"]
    Client -->|"HTTP :8081"| OS["order-service"]
    Client -->|"HTTP :8085"| IS["inventory-service"]

    PS -.->|"Register"| DS
    OS -.->|"Register / Discover"| DS
    IS -.->|"Register"| DS

    OS -->|"LoadBalanced WebClient\nhttp://inventory-service/api/inventory/"| IS

    PS --> Mongo[("MongoDB\nproduct_service")]
    OS --> PgOrder[("PostgreSQL\norder_service")]
    IS --> PgInv[("PostgreSQL\ninventory_service")]
```

## Microservices Overview

| Service | Port | Database | Technology | Base Path |
| :--- | :---: | :--- | :--- | :--- |
| **discovery-server** | `8761` | — | Spring Cloud Netflix Eureka Server (`2026.0.1`) | `/` |
| **product-service** | `8083` | MongoDB (`product_service`) | Spring Web MVC, Spring Data MongoDB, Eureka Client, Lombok | `/api/prod/` |
| **order-service** | `8081` | PostgreSQL (`order_service`) | Spring Web MVC, Spring Data JPA, WebClient (WebFlux), Eureka Client, Lombok | `/api/order/` |
| **inventory-service** | `8085` | PostgreSQL (`inventory_service`) | Spring Web MVC, Spring Data JPA, Eureka Client, Lombok | `/api/inventory/` |

---

## Databases & Schemas

### 1. `product-service` (MongoDB)
- **URI:** `mongodb://localhost:27017/product_service`
- **Property:** `spring.mongodb.uri` (Spring Boot 4.x prefix)
- **Collection:** `product`
  - `id` (`String`)
  - `name` (`String`)
  - `description` (`String`)
  - `price` (`BigDecimal`)

### 2. `order-service` (PostgreSQL)
- **JDBC URL:** `jdbc:postgresql://localhost:5432/order_service`
- **Tables:**
  - `orders` (or configured `@Table` name on `Order`): `id` (`Long`, generated), `order_number` (`String`)
  - `order_line_items`: `id` (`Long`, generated), `sku_code` (`String`), `price` (`BigDecimal`), `quantity` (`Long`)
  - Relationship: `Order` → `@OneToMany(cascade = CascadeType.ALL)` → `List<OrderLineItems>`

### 3. `inventory-service` (PostgreSQL)
- **JDBC URL:** `jdbc:postgresql://localhost:5432/inventory_service`
- **Table:**
  - `inventory`: `id` (`Long`, `IDENTITY`), `sku_code` (`String`), `quantity` (`Long`)

---

## API Endpoints

### `product-service` (`http://localhost:8083`)
- `GET /api/prod/` — List all products
- `POST /api/prod/` — Create a product
  ```json
  {
    "name": "iPhone 15",
    "description": "Apple iPhone 15 128GB",
    "price": 1200.00
  }
  ```
- `PUT /api/prod/{id}` — Update a product
- `DELETE /api/prod/{id}` — Delete a product

### `order-service` (`http://localhost:8081`)
- `POST /api/order/placeOrder` — Place an order
  ```json
  {
    "orderLineItems": [
      {
        "skuCode": "iphone_15",
        "price": 1200.00,
        "quantity": 1
      }
    ]
  }
  ```

### `inventory-service` (`http://localhost:8085`)
- `POST /api/inventory/` — Create an inventory record
  ```json
  {
    "skuCode": "iphone_15",
    "quantity": 100
  }
  ```
- `GET /api/inventory/?skuCode=iphone_15&skuCode=samsung_s24` — Check stock status for one or more SKU codes (returns `List<InventoryResponse>` with `skuCode` and `isInStock`)

---

## Prerequisites

1. **Java 17**
2. **PostgreSQL** running on `localhost:5432` with databases created:
   ```sql
   CREATE DATABASE order_service;
   CREATE DATABASE inventory_service;
   ```
3. **MongoDB** running on `localhost:27017` (the `product_service` database is created automatically on first insert).

## Running the Services

Start `discovery-server` first, then run each service in its own terminal:

```powershell
# 1. discovery-server (port 8761)
cd shopping-microservices/discovery-server
.\mvnw.cmd spring-boot:run

# 2. product-service (port 8083)
cd shopping-microservices/product-service
.\mvnw.cmd spring-boot:run

# 3. order-service (port 8081)
cd shopping-microservices/order-service
.\mvnw.cmd spring-boot:run

# 4. inventory-service (port 8085)
cd shopping-microservices/inventory-service
.\mvnw.cmd spring-boot:run
```

Open the Eureka dashboard at http://localhost:8761 to verify all services are registered and `UP`.

## Notes
- Update PostgreSQL credentials in each service's `src/main/resources/application.properties` if your local setup differs.
- GitHub repository: `git@github.com:Negipriyanshu/shopping-microservices.git` (SHA-256 object format).

## Changelog
- **Service Discovery (`discovery-server`):**
  - Added Eureka Server (`discovery-server`, port `8761`) using Spring Cloud `2026.0.1`.
  - Converted root `shopping-microservices/pom.xml` into a parent POM managing `spring-boot-starter-parent:4.2.1` and `spring-cloud-dependencies`.
  - Registered `product-service`, `order-service`, and `inventory-service` as Eureka clients and verified all 3 appear as `UP` in the Eureka dashboard.
- **Inter-service communication (`order-service` ↔ `inventory-service`):**
  - Configured `@LoadBalanced WebClient.Builder` in `order-service` to call `inventory-service` via Eureka (`GET http://inventory-service/api/inventory/?skuCode=...`).
  - Added `InventoryResponse` DTO in both `order-service` and `inventory-service`.
  - Updated `inventory-service` (`server.port=8085`) with `findBySkuCodeIn(List<String>)` to return stock status (`quantity > 0`) for multiple SKUs in a single call.
  - Updated `OrderService.placeOrder` to verify all requested items are in stock before saving the order, throwing an `IllegalArgumentException` if any item is out of stock.
- **order-service:** Configured with PostgreSQL (`order_service`, port `8081`) and `POST /api/order/placeOrder`.
- **inventory-service:** Configured with PostgreSQL (`inventory_service`, port `8085`) and inventory CRUD endpoints.
- **product-service:** Configured with MongoDB (`product_service`, port `8083`) using Spring Boot 4's `spring.mongodb.uri`.
- **Docs:** Added `README.md` with architecture diagram, database schemas, API endpoints, and changelog.
