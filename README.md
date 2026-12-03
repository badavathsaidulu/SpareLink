# Spare Connect

Smart Marketplace for Spare Parts & Discontinued Products (Automotive Garages & Mobile Repair Centers).

## Tech Stack
- **Backend:** Java 21, Spring Boot 3.3.3, Spring Data JPA, Hibernate, Jakarta Validation
- **Database:** H2 in-memory database (MySQL mode) by default for zero-dependency startup; MySQL 8+ schema included in `src/main/resources/schema-mysql.sql`
- **Frontend:** React 18 (CDN + Babel) single-page application in `src/main/resources/static/`

## Core Modules & Features
1. **Dual Marketplace Hubs:**
   - **Automotive Garage Hub:** Regular spare parts + rare/discontinued automotive stock (NOS carburetors, distributors, clutch sets, brake calipers, starter motors).
   - **Mobile Electronics Hub:** Regular spare parts + rare/discontinued mobile components (OEM displays, batteries, camera modules, logic boards).
2. **Search, Filtering & Geo-Distance:**
   - Filter by section, module type (`SPARE_PART` / `DISCONTINUED`), category, brand, compatible model, condition, max price, city, and Haversine distance radius.
3. **Direct Two-Way Inquiries & Order Reservation:**
   - Threaded buyer-seller chat (`AVAILABILITY`, `FITMENT_CHECK`, `PRICE_OFFER`, `GENERAL`).
   - Order placement with automatic stock deduction, status transitions (`CONFIRMED`, `READY_FOR_PICKUP`, `COMPLETED`, `CANCELLED` with stock restoration), and notifications.
4. **Trust, Reviews & Moderation:**
   - Mandatory condition diagnostic fields (`workingStatus`, `damageDetails`, `repairHistory`).
   - Product & workshop ratings/reviews with automatic seller rating updates.
   - Fraud/counterfeit reporting that flags suspicious listings and supports Admin resolution (`RESOLVED_REMOVED` / `DISMISSED`).
5. **AI Assistant:**
   - Fitment & compatibility lookup (model, part, and OEM part number).
   - Smart search typo correction (e.g., `cluch` → `clutch`).
   - Image-based spare part identification, with optional live Google Gemini enrichment when `gemini.api.key` is configured in `src/main/resources/application.properties` and automatic local fallback otherwise.

## Running the Application

### Prerequisites
- **JDK 21** installed (ensure `JAVA_HOME` points to JDK 21).

### Start Server (Windows PowerShell)
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.11"
.\mvnw.cmd spring-boot:run
```

Then open:
- **App URL:** `http://localhost:8085`
- **H2 Console:** `http://localhost:8085/h2-console` (JDBC URL: `jdbc:h2:mem:sparelinkdb`, Username: `sa`, Password: empty)

### Run Tests
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.11"
.\mvnw.cmd test
```

## Pre-Seeded Demo Profiles & OTP Login
You can switch demo roles directly in the top navbar or sign in via **OTP Login** (test OTP: `123456`):
- **Customer:** Rahul Sharma (`+919876543210`)
- **Automotive Garage Owner (Verified):** Rajesh Mistry — Shree Ram Auto Garage & Spares (`+919820112233`)
- **Mobile Repair Shop Owner (Verified):** Vikram Patel — iFix Mobile Tech & Display Lab (`+919702233445`)
- **Admin:** Spare Connect Admin (`+919999900000`)

## Switching to MySQL 8+
1. Run `src/main/resources/schema-mysql.sql` on your MySQL server (or let Hibernate auto-create tables after creating the `spareconnect` database).
2. In `src/main/resources/application.properties`, comment out the H2 datasource properties and uncomment the MySQL datasource block with your MySQL credentials.
