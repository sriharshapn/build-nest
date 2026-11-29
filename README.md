# Build Nest — Home Construction, Interior Design & Floor Plan Platform

**Build Nest** is a full-stack home construction and interior design platform combining:
- **Spring Boot + MySQL Backend (`backend/`)**: REST APIs for Land Listings, Home Blueprints, Interior Designs, Colour Studio, Custom Floor Plans, Construction Materials & Suppliers, and Construction Professionals, with AI-ready modular interfaces.
- **Roomwright Web Frontend (`homedesign/`)**: Interactive Flask UI featuring Ready-made Combinations, **Colour Studio** (50+ interior colours, rainbow HEX picker, harmonies, saved palettes), and **Floor Plan Studio** (2D SVG floor-plan editor with plot boundaries, blueprint matching, and budget estimation).

---

## 1. Prerequisites & Requirements Installation

Install the following on your machine before running the project:

1. **Java JDK 21+** (tested with JDK 21–25)
   - Verify: `java -version`
2. **Apache Maven 3.9+** (or use the cached Maven in `%USERPROFILE%\.m2\maven\`)
   - Verify: `mvn -version`
3. **MySQL Server 8+** (running locally on `localhost:3306`)
   - Windows: [MySQL Community Installer](https://dev.mysql.com/downloads/installer/)
   - macOS: `brew install mysql && brew services start mysql`
   - Ubuntu/Debian: `sudo apt update && sudo apt install mysql-server && sudo systemctl start mysql`
4. **Python 3.10+** and Flask dependencies:
   ```bash
   cd homedesign
   pip install -r requirements.txt
   ```

---

## 2. Local MySQL Database Setup (Independent per Developer)

Each developer runs their own local MySQL instance on `localhost:3306`. No remote database or personal IP is required.

- **Database name:** `homebuild_db` (created automatically on first startup via `createDatabaseIfNotExist=true`, or manually via [`backend/sql/schema_setup.sql`](backend/sql/schema_setup.sql)).
- **Tables & Sample Data:** Hibernate (`spring.jpa.hibernate.ddl-auto=update`) creates all tables automatically, and `DataInitializer` seeds sample Indian data on first startup without duplicating rows on restarts:
  - 15 Land listings, 15 Blueprints, 20 Interior designs, 50 Interior colours, 10 Suppliers, 30 Products, and 20 Construction professionals.
- **Credentials:** Set `DB_USERNAME` and `DB_PASSWORD` environment variables (or copy [`backend/src/main/resources/application.properties.example`](backend/src/main/resources/application.properties.example)).

---

## 3. Starting & Stopping the Servers (Windows `.bat` Scripts)

### Start Both Servers
Double-click or run from the project root:
```bat
start-servers.bat
```
- Prompts for your local MySQL password (if `DB_PASSWORD` is not already set).
- Builds `backend/target/homebuild-backend-1.0.0.jar`.
- Starts **Spring Boot Backend** on `http://localhost:8080`.
- Starts **Flask Frontend** on `http://127.0.0.1:5000`.

### Stop Both Servers
Double-click or run from the project root:
```bat
stop-servers.bat
```
- Cleanly stops the processes listening on ports `8080` and `5000`.

---

## 4. Running Manually (macOS / Linux / PowerShell)

**Terminal 1 — Backend (port 8080):**
```bash
cd backend
export DB_USERNAME=root
export DB_PASSWORD=your_local_mysql_password
mvn clean spring-boot:run
```

**Terminal 2 — Frontend (port 5000):**
```bash
cd homedesign
python app.py
```

Open **http://127.0.0.1:5000** in your browser.

---

## 5. Additional Documentation

- Backend setup details: [`backend/README.md`](backend/README.md)
- REST API endpoints & JSON examples: [`backend/API_DOCUMENTATION.md`](backend/API_DOCUMENTATION.md)
- Postman collection: [`backend/postman_collection.json`](backend/postman_collection.json)
