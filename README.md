# Customer Management System

Small full-stack customer management system using:

- Java 8
- Spring Boot (Maven)
- MariaDB
- JUnit
- React JS
- Axios

## 1. Project Structure

- backend: Spring Boot REST API and business logic
- frontend: React application
- backend/sql/ddl.sql: Database schema
- backend/sql/dml.sql: Seed and sample data

## 2. Technology Versions

All libraries below are free/open-source and stable releases.

### Backend
- Spring Boot 2.7.18
- MariaDB Java Client 3.1.4
- Apache POI 5.2.5
- JUnit 5 (via spring-boot-starter-test)

### Frontend
- React 18.2.0
- Axios 1.7.2
- react-scripts 5.0.1

## 3. Features

### Customer Management
- Create customer
- Update customer
- View single customer
- View customers in paginated table list

### Data Model Requirements Covered
- Name (mandatory)
- Date of birth (mandatory)
- NIC number (mandatory, unique)
- Mobile numbers (optional, multiple)
- Family members (multiple, each one is also a customer)
- Addresses (optional, multiple):
  - Address line 1
  - Address line 2
  - City
  - Country

### Master Data
- Cities and Countries stored in dedicated master tables (`cities`, `countries`)
- Frontend does not expose separate maintenance screens for these tables
- Backend resolves/creates master rows while saving customer addresses

### Bulk Upload (Excel)
- Upload `.xlsx` file
- Asynchronous processing to avoid request timeout for large files
- Status API to track import progress
- Chunked DB upsert for create/update by NIC number
- Streamed Excel parsing using Apache POI SAX API to reduce memory use

## 4. API Endpoints

Base URL: `http://localhost:8081/api`

- `POST /customers` create customer
- `PUT /customers/{id}` update customer
- `GET /customers/{id}` view customer
- `GET /customers?page=0&size=20&search=` list customers
- `POST /customers/bulk-upload` upload Excel file (`multipart/form-data` with `file`)
- `GET /customers/bulk-upload/{jobId}` get bulk import status

## 5. Excel Format for Bulk Upload

Use the first sheet with header row. Required columns:

- `Name`
- `DateOfBirth`
- `NICNumber`

Accepted date formats:
- `yyyy-MM-dd`
- `M/d/yyyy`
- `MM/dd/yyyy`
- `d/M/yyyy`
- `dd/MM/yyyy`

Large file note:
- File with very high row count is processed asynchronously.
- UI polls status API for progress.

## 6. Database Setup (MariaDB)

1. Create database and tables:
   - Run `backend/sql/ddl.sql`
2. Insert seed/sample data:
   - Run `backend/sql/dml.sql`

Default backend DB config (`backend/src/main/resources/application.properties`):

- URL: `jdbc:mariadb://localhost:3307/customer_management`
- Username: `root`
- Password: `root`

Update these values if your local setup is different.

## 7. Run Backend

From `backend` folder:

```bash
mvn clean spring-boot:run
```

App runs on `http://localhost:8081`.

## 8. Run Frontend

From `frontend` folder:

```bash
npm install
npm start
```

App runs on `http://localhost:3000`.

## 9. Testing

Backend tests:

```bash
mvn test
```

Included tests:
- Service test for customer creation validation
- Service test for bulk chunk upsert logic
- Controller test for customer fetch endpoint

## 10. Minimal DB Calls Strategy

- Customer list uses paginated query.
- Detailed customer fetch uses entity graph to reduce repeated lazy-load calls.
- Address city/country resolution batches master lookups and creates missing values in batches.
- Bulk import:
  - Reads Excel rows using streaming SAX parser
  - Processes data in chunks (`app.bulk.chunk-size`, default 5000)
  - Single chunk query to find existing NICs, then `saveAll` upsert


