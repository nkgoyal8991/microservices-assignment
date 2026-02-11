# E-Commerce Microservices

## Project Setup Instructions

### Prerequisites

Before you begin, ensure you have the following installed:

1. **Java Development Kit (JDK) 17 or higher**
   - Verify: `java -version`
   - Download from [Oracle](https://www.oracle.com/java/technologies/downloads/#java17) or [Adoptium](https://adoptium.net/)

2. **Apache Maven 3.8 or higher**
   - Verify: `mvn -version`
   - Download from [Apache Maven](https://maven.apache.org/download.cgi)

### Installation Steps

#### Step 1: Clone/Download the Project
```bash
cd java-assignment-koerber
```

#### Step 2: Build the Project
```bash
# From project root directory
mvn clean install
```
This will download dependencies, compile code, run tests, and package the applications.

#### Step 3: Start the Services

**Start Inventory Service (Port 8081)** - Open first terminal:
```bash
cd inventory-service
mvn spring-boot:run
```
Wait for: `Started InventoryServiceApplication`

**Start Order Service (Port 8082)** - Open second terminal:
```bash
cd order-service
mvn spring-boot:run
```
Wait for: `Started OrderServiceApplication`

#### Step 4: Verify Services
Open your browser and access:
- Inventory Service: http://localhost:8081/swagger-ui.html
- Order Service: http://localhost:8082/swagger-ui.html

## API Documentation

### Inventory Service (Port 8081)

**Base URL:** `http://localhost:8081`

#### GET /inventory/{productId}
Get inventory details for a product with batches sorted by expiry date (FEFO).

**Request:**
```http
GET /inventory/1002
```

**Response:**
```json
{
  "productId": 1002,
  "productName": "Smartphone",
  "batches": [
    {
      "batchId": 9,
      "quantity": 29,
      "expiryDate": "2026-05-31"
    },
    {
      "batchId": 10,
      "quantity": 83,
      "expiryDate": "2026-11-15"
    }
  ]
}
```

#### POST /inventory/update
Update inventory by reserving stock (deducts from batches using FEFO).

**Request:**
```http
POST /inventory/update
Content-Type: application/json

{
  "productId": 1002,
  "quantity": 5
}
```

**Response:**
```json
{
  "productId": 1002,
  "productName": "Smartphone",
  "quantityReserved": 5,
  "reservedFromBatchIds": [9],
  "message": "Inventory updated successfully."
}
```

**Error Response (Insufficient Stock):**
```json
{
  "error": "Insufficient stock for product 1002"
}
```

### Order Service (Port 8082)

**Base URL:** `http://localhost:8082`

#### POST /order
Place an order for a product. The service validates inventory and reserves stock.

**Request:**
```http
POST /order
Content-Type: application/json

{
  "productId": 1002,
  "quantity": 3
}
```

**Success Response:**
```json
{
  "orderId": 11,
  "productId": 1002,
  "productName": "Smartphone",
  "quantity": 3,
  "status": "PLACED",
  "orderDate": "2026-02-10",
  "reservedFromBatchIds": [9],
  "message": "Order placed. Inventory reserved."
}
```

**Error Response (Insufficient Stock):**
```json
{
  "error": "Insufficient stock for product 1002"
}
```

### Using Swagger UI

For interactive API testing:
- **Inventory Service:** http://localhost:8081/swagger-ui.html
- **Order Service:** http://localhost:8082/swagger-ui.html

Swagger UI allows you to:
- View all endpoints and schemas
- Try APIs directly in browser
- See example requests and responses

### Sample Product IDs
- 1001: Laptop
- 1002: Smartphone
- 1003: Tablet
- 1004: Headphones
- 1005: Smartwatch

## Testing Instructions

### Run All Tests
```bash
# From project root - runs all tests and generates coverage reports
mvn clean test
```

### Run Tests for Specific Service
```bash
# Inventory Service only
cd inventory-service
mvn test

# Order Service only
cd order-service
mvn test
```

### Test Coverage

This project achieves **80%+ code coverage** for all classes using JUnit 5, Mockito, and JaCoCo.

**Inventory Service Tests (5 test classes):**
- `InventoryServiceImplTest` - Unit tests for inventory business logic with FEFO strategy
- `InventoryControllerIntegrationTest` - Integration tests for REST API endpoints
- `InventoryClientTest` - Tests for REST client used by Order Service
- `FefoInventoryHandlerTest` - Unit tests for FEFO sorting and stock reservation logic
- `InventoryHandlerFactoryTest` - Tests for factory pattern implementation
- `GlobalExceptionHandlerTest` - Tests for exception handling and error responses

**Order Service Tests (4 test classes):**
- `OrderServiceImplTest` - Unit tests with mocked inventory client
- `OrderControllerIntegrationTest` - Integration tests with MockBean for external service
- `GlobalExceptionHandlerTest` - Tests for order exception handling

### View Coverage Reports

After running `mvn test`, view detailed HTML coverage reports:

**Inventory Service:**
```bash
# Open in browser
inventory-service/target/site/jacoco/index.html
```

**Order Service:**
```bash
# Open in browser
order-service/target/site/jacoco/index.html
```

### Expected Test Results
```
[INFO] Tests run: 50+, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### Troubleshooting Tests
If tests fail:
1. Ensure Java 17+ and Maven 3.8+ are installed (`java -version`, `mvn -version`)
2. Run `mvn clean` before running tests to clear cached artifacts
3. Check that ports 8081 and 8082 are not in use during integration tests
4. Verify Lombok annotation processing is configured (already set in pom.xml)
