# HomeBuild — Home Construction & Design Platform (Backend)

A clean, modular **Spring Boot + MySQL REST API backend** for a Home Construction, Planning, Interior Design, Material Marketplace, and Construction Professional Marketplace platform, integrated with the **Roomwright** frontend (`../homedesign`).

Each developer runs their own **independent local MySQL** database (`homebuild_db`) on `localhost:3306`—no shared remote database or personal IP dependency.

---

## 1. Tech Stack

- **Java 21+** (tested on JDK 21–25)
- **Spring Boot 3.5.5**
- **Spring Web** (REST APIs)
- **Spring Data JPA & Hibernate** (`ddl-auto=update`)
- **Jakarta Validation** (`@Valid` request validation)
- **MySQL 8+** (`homebuild_db`)
- **Maven**

---

## 2. Project Architecture

```
com.homebuild.backend
├── config          # CORS configuration & DataInitializer (idempotent startup seed data)
├── controller      # REST Controllers (/api/lands, /api/blueprints, /api/interiors,
│                   #   /api/products, /api/suppliers, /api/professionals,
│                   #   /api/combinations, /api/auth, /api/ai)
├── dto             # Request/Response DTOs with Jakarta Validation
├── entity          # JPA Entities mapped to MySQL tables
├── exception       # Custom exceptions & @RestControllerAdvice GlobalExceptionHandler
├── repository      # Spring Data JPA Repositories with search & filter queries
└── service         # Business logic & AI-ready recommendation/estimation interfaces
    └── recommendation
```

### AI-Ready Modular Design
All intelligent features are abstracted behind interfaces in `service/recommendation/` with rule-based fallbacks so the app runs without API keys:
- `BlueprintRecommendationEngine`
- `InteriorRecommendationEngine`
- `ProfessionalRecommendationEngine`
- `InteriorVisualizationEngine`
- `BudgetEstimationEngine`

---

## 3. Local MySQL Setup (Independent per Developer)

### Step 1: Install MySQL
- **Windows:** Install [MySQL Community Server](https://dev.mysql.com/downloads/installer/) (keep default port `3306` and set your local `root` password).
- **macOS:** `brew install mysql && brew services start mysql`
- **Ubuntu/Debian:** `sudo apt update && sudo apt install mysql-server && sudo systemctl start mysql`

### Step 2: Create the Database (Optional)
Spring Boot is configured with `createDatabaseIfNotExist=true`, so `homebuild_db` is created automatically on first run.
If you prefer to create it manually, run [`sql/schema_setup.sql`](sql/schema_setup.sql):
```sql
CREATE DATABASE IF NOT EXISTS homebuild_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

### Step 3: Configure Your Local MySQL Credentials
No personal credentials are hardcoded. See [`src/main/resources/application.properties.example`](src/main/resources/application.properties.example) for a template.

**Option A — Environment Variables (Recommended):**
- **Windows (PowerShell):**
  ```powershell
  $env:DB_USERNAME="root"
  $env:DB_PASSWORD="your_local_mysql_password"
  ```
- **macOS / Linux:**
  ```bash
  export DB_USERNAME=root
  export DB_PASSWORD=your_local_mysql_password
  ```

**Option B — Edit `application.properties` directly:**
Update `spring.datasource.username` and `spring.datasource.password` in `src/main/resources/application.properties`.

Hibernate (`spring.jpa.hibernate.ddl-auto=update`) automatically creates/updates all tables, and `DataInitializer` seeds sample Indian data on first startup (idempotent — it checks `count() == 0` so restarts never duplicate rows).

---

## 4. Running the Backend & Frontend

### Start the Spring Boot Backend
```bash
cd backend
mvn clean spring-boot:run
```
Or build and run the JAR:
```bash
mvn clean package
java -jar target/homebuild-backend-1.0.0.jar
```
Backend runs on `http://localhost:8080`.

### Start the Existing Roomwright Frontend
```bash
cd homedesign
pip install -r requirements.txt
python app.py
```
Frontend runs on `http://127.0.0.1:5000` and connects to `http://localhost:8080` (configurable via `BACKEND_URL`).

### Run Automated Tests (Uses H2 in MySQL mode)
```bash
cd backend
mvn test
```

---

## 5. Seeded Sample Data (Automatic on First Startup)

- **15 Land Listings** (Bengaluru, Mysuru, Mangaluru, Chennai, Hyderabad)
- **15 Blueprint Designs** (20x30, 30x40, 30x50, 40x60, 50x80 plots)
- **20 Interior Designs** (Living room, Bedroom, Kitchen, Bathroom × Modern, Minimal, Luxury, Boho, Classic with color palettes)
- **10 Suppliers / Stores**
- **30 Construction & Interior Products**
- **20 Construction Professionals**

---

## 6. Documentation & Testing

- Full endpoint reference with request/response examples: [`API_DOCUMENTATION.md`](API_DOCUMENTATION.md)
- Ready-to-import Postman collection: [`postman_collection.json`](postman_collection.json)
