# Transaction API

A Spring Boot REST API for storing purchase transactions in USD and retrieving them with real-time currency conversion via the [US Treasury Reporting Rates of Exchange API](https://fiscaldata.treasury.gov/datasets/treasury-reporting-rates-exchange/treasury-reporting-rates-of-exchange).

## Tech Stack

- Java 17
- Spring Boot 4.0.6
- Spring Data JPA (H2 database — in-memory or file-based)
- Spring WebFlux (WebClient for Treasury API calls)
- Spring Retry
- SpringDoc OpenAPI 3 (Swagger UI)
- Lombok

---

## Running Locally

### Prerequisites

- Java 17+
- Maven 3.9+ (bundled with IntelliJ, VS Code, and most IDEs — no separate install needed if using an IDE)

### Start the application

```bash
mvn spring-boot:run
```

The API starts on `http://localhost:8080`.

### Database

The application uses an **H2 database** with two modes available in [`application.properties`](src/main/resources/application.properties). Uncomment the pair you want and comment out the other.

**In-memory — data resets on every restart:**
```properties
spring.datasource.url=jdbc:h2:mem:purchasedb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
spring.jpa.hibernate.ddl-auto=create-drop
```

**File-based — data persists across restarts:**
```properties
spring.datasource.url=jdbc:h2:file:./data/purchasedb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
spring.jpa.hibernate.ddl-auto=update
```

The file-based option writes the database to a `data/` folder in the directory where the application is started. The `ddl-auto=update` setting adds new columns or tables automatically if the schema changes but never drops existing data.


| Field    | Value          |
|----------|----------------|
| JDBC URL | matches the `spring.datasource.url` value above |
| Username | `sa`           |
| Password | *(leave blank)* |

---

## API Documentation (Swagger UI)

Interactive API documentation is available via Swagger UI once the application is running:

```
http://localhost:8080/swagger-ui.html
```

The raw OpenAPI spec is available at:

```
http://localhost:8080/v3/api-docs
```

---

## API Endpoints

### POST /transaction — Store a transaction

Stores a new purchase transaction. The amount must be submitted in USD.

**Rules:**
- `amount` must be a positive value with no more than 2 decimal places
- `description` must not exceed 50 characters
- `transactionDate` must not be in the future (format: `YYYY-MM-DD`)
- `currency` must be `USD` and is automatically default as such if no value is provided

**curl example:**

```bash
curl -X POST http://localhost:8080/transaction \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Hotel stay",
    "transactionDate": "2024-05-10",
    "amount": 200.50
  }'
```

**Example response (201 Created):**

```json
{
  "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "description": "Hotel stay",
  "transactionDate": "2024-05-10",
  "originalCurrency": "USD",
  "originalAmount": 200.50
}
```

---

### GET /transaction/{id}?currency={currency} — Retrieve with currency conversion

Retrieves a stored transaction by its UUID and converts the original USD amount to the specified target currency using the most recent Treasury exchange rate on or before the transaction date.

**Rules:**
- `currency` must be a valid Treasury API `country_currency_desc` value — this is the **full country and currency name**, not a currency code. Use the descriptive name exactly as it appears in the Treasury dataset, for example:
  - `Canada-Dollar` *(not `CAD`)*
  - `Japan-Yen` *(not `JPY`)*
  - `Euro Zone-Euro` *(not `EUR`)*
  - `United Kingdom-Pound` *(not `GBP`)*
- The full list of accepted values is available in the Swagger UI dropdown for the `currency` parameter
- The exchange rate used must have been recorded within 6 months of the transaction date — if no qualifying rate exists a `422` is returned

**curl example:**

```bash
curl "http://localhost:8080/transaction/3fa85f64-5717-4562-b3fc-2c963f66afa6?currency=Canada-Dollar"
```

**Example response (200 OK):**

```json
{
  "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
  "description": "Hotel stay",
  "transactionDate": "2024-05-10",
  "originalCurrency": "USD",
  "originalAmount": 200.50,
  "targetCurrency": "Canada-Dollar",
  "exchangeRate": 1.36,
  "convertedAmount": 272.68
}
```

---

## Running Tests

The test suite includes unit tests, Spring MVC slice tests (`@WebMvcTest`), JPA slice tests (`@DataJpaTest`), and a full-context integration test that verifies retry behaviour through the AOP proxy.
