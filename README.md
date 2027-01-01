# Shopping Microservices

A Spring Boot microservices project (`Spring Boot 4.2.1`, `Java 17`) with separate services and databases for products, orders, and inventory.

## Architecture

```mermaid
flowchart LR
    Client["Client (REST / Postman / curl)"]

    Client -->|"HTTP :8083"| PS["product-service"]
    Client -->|"HTTP :8081"| OS["order-service"]
    Client -->|"HTTP :8080"| IS["inventory-service"]

    PS --> Mongo[("MongoDB\nproduct_service")]
    OS --> PgOrder[("PostgreSQL\norder_service")]
    IS --> PgInv[("PostgreSQL\ninventory_service")]
```

## Microservices Overview

| Service | Port | Database | Technology | Base Path |
| :--- | :---: | :--- | :--- | :--- |
| **product-service** | `8083` | MongoDB (`product_service`) | Spring Web MVC, Spring Data MongoDB, Lombok | `/api/prod/` |
| **order-service** | `8081` | PostgreSQL (`order_service`) | Spring Web MVC, Spring Data JPA, Lombok | `/api/order/` |
| **inventory-service** | `8080` | PostgreSQL (`inventory_service`) | Spring Web MVC, Spring Data JPA, Lombok | `/api/inventory/` |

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

### `inventory-service` (`http://localhost:8080`)
- `POST /api/inventory/` — Create an inventory record
  ```json
  {
    "skuCode": "iphone_15",
    "quantity": 100
  }
  ```
- `GET /api/inventory/{skuCode}` — Check if a SKU is in stock *(note: path mapping in `InventoryController` currently uses `{id}` — update to `{skuCode}` to match `@PathVariable String skuCode`)*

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

Run each service from its own directory:

```powershell
# product-service (port 8083)
cd shopping-microservices/product-service
.\mvnw.cmd spring-boot:run

# order-service (port 8081)
cd shopping-microservices/order-service
.\mvnw.cmd spring-boot:run

# inventory-service (port 8080)
cd shopping-microservices/inventory-service
.\mvnw.cmd spring-boot:run
```

## Notes
- Update PostgreSQL credentials in each service's `src/main/resources/application.properties` if your local setup differs.
- GitHub repository: `git@github.com:Negipriyanshu/shopping-microservices.git` (SHA-256 object format).

## Changelog
- **order-service:** Added `@Service` to `OrderService`, `@Entity` to `OrderLineItems`, fixed `Order.id` generation strategy and table name, verified `POST /api/order/placeOrder` with temporary H2, migrated from MySQL to PostgreSQL (`order_service`, port `8081`), tested placing single-item and multi-item orders.
- **inventory-service:** Added `@Id` to `Inventory.id`, migrated from MySQL to PostgreSQL (`inventory_service`, port `8080`), fixed static builder call warning (`Inventory.builder()`), verified `POST /api/inventory/` with temporary H2 and PostgreSQL.
- **product-service:** Configured `server.port=8083` and MongoDB URI using Spring Boot 4's `spring.mongodb.uri=mongodb://localhost:27017/product_service`, verified product creation in `product_service` database.
- **Repo:** Initialized Git with SHA-256 object format and pushed to GitHub.
- **Docs:** Added `README.md` with architecture diagram, database schemas, API endpoints, and changelog.
