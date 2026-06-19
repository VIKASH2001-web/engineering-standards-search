# Engineering Standards Search Engine

A scalable REST API for searching, filtering, and managing engineering standards documents (ISO, ASTM, IEEE, NFPA, etc.) — built to mirror the type of standards-content search products used in engineering/STEM organizations.

## Features

- **Full-text keyword search** across title, description, and keyword fields
- **Custom relevance ranking algorithm** (TF-IDF inspired): weighted scoring across title/keywords/description matches, frequency boosting, and recency bonus
- **Multi-filter search**: category, organization, status, published date range
- **Pagination & sorting**: by relevance, date, or title
- **Full CRUD API** for managing standards records
- **Dockerized** with multi-stage build for lightweight production images
- **CI pipeline** via GitHub Actions: build, test, package, and Docker image build on every push
- **Unit + integration tests**: Mockito-based service tests and MockMvc-based API tests using an in-memory H2 database

## Tech Stack

Java 17, Spring Boot 3.2, Spring Data JPA, MySQL 8, Maven, Docker, Docker Compose, JUnit 5, Mockito, GitHub Actions CI.

## Architecture

```
Controller Layer  → REST endpoints (SearchController, StandardController)
Service Layer     → Business logic + relevance scoring (SearchService, StandardService)
Repository Layer  → Spring Data JPA with custom JPQL queries
Model Layer       → Standard entity (JPA)
DTO Layer         → Request/response contracts decoupled from entity
```

## Running Locally

### Option 1: Docker Compose (recommended)
```bash
docker-compose up --build
```
App runs at `http://localhost:8080`, MySQL at `localhost:3306`.

### Option 2: Manual
```bash
mvn clean install
mvn spring-boot:run
```
Update `application.properties` with your local MySQL credentials first.

### Seed sample data
```bash
mysql -u root -p standards_db < sample-data.sql
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|--------------|
| GET | `/api/search?keyword=steel&category=Materials` | Quick search with query params |
| POST | `/api/search` | Full search with JSON body (filters, pagination, sort) |
| GET | `/api/search/filters` | Returns available categories & organizations |
| POST | `/api/standards` | Create a new standard |
| GET | `/api/standards/{id}` | Get standard by ID |
| PUT | `/api/standards/{id}` | Update a standard |
| DELETE | `/api/standards/{id}` | Delete a standard |
| GET | `/api/standards/stats` | Count of standards by status |

### Example request
```bash
curl "http://localhost:8080/api/search?keyword=steel&sortBy=relevance"
```

### Example response
```json
{
  "results": [
    {
      "id": 1,
      "title": "Structural Steel Standard",
      "category": "Materials",
      "standardCode": "ASTM-A36",
      "organization": "ASTM",
      "status": "ACTIVE",
      "relevanceScore": 4.5
    }
  ],
  "totalResults": 1,
  "page": 0,
  "totalPages": 1,
  "queryTimeMs": 12
}
```

## Running Tests
```bash
mvn test
```
Includes:
- `SearchServiceTest` — unit tests for relevance scoring logic (Mockito)
- `SearchControllerIntegrationTest` — full API integration tests against an in-memory H2 database

## CI/CD

GitHub Actions (`.github/workflows/ci.yml`) runs on every push/PR to `main`/`develop`:
1. Build with Maven
2. Run unit + integration tests
3. Package JAR
4. Build Docker image

## Future Improvements
- Elasticsearch integration for true full-text indexing at scale
- Redis caching layer for frequent queries
- OAuth2/JWT-secured admin endpoints for standard management
