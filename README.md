# Restaurant Table Reservation and Menu Management System

Full-stack restaurant operations web application built with **Angular 22**, **Spring Boot 4.2.0 (JDK 27)**, and **MySQL InnoDB**.

---

## Tech Stack (Pre-Configured for JDK 27 on Windows)

| Layer | Technology |
| :--- | :--- |
| Frontend | Angular 22 (Zoneless + Signals + Reactive Forms + Router + HttpClient), Bootstrap 5.3, TypeScript 6.0 |
| Backend | Spring Boot 4.2.0 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`), Java 27 |
| Database | MySQL 8+ / 26.10 InnoDB (`restaurant_db`) |
| API Testing | Postman Collection v2.1 included in `postman/` |

---

## Folder Structure

```text
restaurant-reservation-system/
├── backend/                  # Spring Boot 4.2.0 Maven project (JDK 27)
├── frontend/                 # Angular 22 standalone application
├── database/
│   ├── schema_and_sample_data.sql
│   └── ER_Diagram.md
├── docs/
│   └── API_ENDPOINTS.md
├── postman/
│   └── Restaurant_Reservation_API.postman_collection.json
├── start-frontend.bat        # One-click Windows launcher for Angular UI
└── README.md
```

---

## Step-by-Step Setup Guide (Windows)

### Step 1: Set Up MySQL Database
1. Ensure your local MySQL service is running on port `3306`.
2. Open your MySQL client (MySQL Command Line, DataGrip, or MySQL Workbench) and run:
   `database/schema_and_sample_data.sql`
   This creates `restaurant_db`, all 5 InnoDB tables with PK/FK/UNIQUE/CHECK constraints, and realistic seed data (using `CURDATE()` so today's dashboard is immediately populated).

### Step 2: Configure Your MySQL Password Locally (Without Committing Secrets)
1. Go to the `backend/` folder.
2. Copy `application-local.properties.example` and rename the copy to:
   `application-local.properties`
3. Open `backend/application-local.properties` and enter your local MySQL username and password:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=YOUR_ACTUAL_MYSQL_PASSWORD
   ```
   *(This file is in `.gitignore`, so your password will never be pushed to GitHub.)*

### Step 3: Run the Spring Boot Backend in IntelliJ IDEA (JDK 27)
1. Open **IntelliJ IDEA** -> **File** -> **Open** -> select `restaurant-reservation-system/backend/pom.xml` -> **Open as Project**.
2. Verify SDK is set to **JDK 27**: **File** -> **Project Structure** -> **Project** -> SDK = `27`, Language level = `27`.
3. Wait for IntelliJ's built-in Maven to download dependencies (click the **Reload All Maven Projects** icon in the Maven tool window if needed).
4. Open `src/main/java/com/restaurant/reservation/RestaurantReservationApplication.java` and click the green **Run** button.
5. Backend is live at: `http://localhost:8080/api/dashboard/summary`

### Step 4: Run the Angular Frontend
1. Make sure **Node.js LTS** (v24 or v26) is installed (`node -v` in Command Prompt / PowerShell).
2. Double-click `start-frontend.bat` **OR** open a terminal inside `frontend/` and run:
   ```cmd
   npm install
   npm start
   ```
3. Open your browser at: `http://localhost:4200`

### Step 5: Test APIs with Postman
1. Open **Postman** -> **Import** -> select `postman/Restaurant_Reservation_API.postman_collection.json`.
2. Run requests across all 6 folders, including the built-in negative tests:
   - **Overlapping Reservation** (`409 Conflict`)
   - **Guest Count Above Table Capacity** (`400 Bad Request`)
   - **Delete Table with Active Booking** (`409 Conflict`)
   - **Cancel Reservation & Re-check Availability** (`200 OK`)

---

## Business Rules Implemented
- **Overlap Prevention**: Rejects overlapping `BOOKED` or `CHECKED_IN` reservations for the same table and date (`409 Conflict`).
- **Capacity Enforcement**: Rejects reservations when `guestCount > table.seatingCapacity` (`400 Bad Request`).
- **Out-of-Service Protection**: Prevents booking tables marked `OUT_OF_SERVICE`.
- **Cancellation Re-opens Slot**: Marking a reservation `CANCELLED`, `COMPLETED`, or `NO_SHOW` immediately frees that interval in `/api/reservations/availability`.
- **Safe Deletion Rules**: Blocks deleting categories with items, or tables/customers with reservations (`409 Conflict`), guiding staff to deactivate or cancel instead.
