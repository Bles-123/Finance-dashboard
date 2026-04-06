# 💰 Finance Dashboard

A role-based finance management web application built with **Java 17**, **Spring Boot 3**, **Spring MVC**, **Spring Security**, **Thymeleaf**, and **H2 in-memory database**.

---

## 📸 Screenshots

### Login Page
> `http://localhost:8080/login`

![Login Page](<img width="1290" height="908" alt="Screenshot 2026-04-06 142909" src="https://github.com/user-attachments/assets/c939386a-3b35-4304-b279-90ea4501fae1" />

)


---

### Admin Dashboard
> `http://localhost:8080/dashboard` *(logged in as admin)*

![Admin Dashboard](<img width="1897" height="709" alt="Screenshot 2026-04-06 150411" src="https://github.com/user-attachments/assets/d6db7866-b01e-481f-8d46-dc3a9e919a55" />
<img width="1901" height="888" alt="Screenshot 2026-04-06 150432" src="https://github.com/user-attachments/assets/36961e98-c148-4d47-87a9-768bbb4bdb65" />

)

The Admin dashboard shows:
- Total Income, Total Expenses, Net Balance summary cards
- Income by Category breakdown table
- Expense by Category breakdown table
- Monthly Net Trend table *(Analyst + Admin only)*
- Recent Transactions widget with View All link

---

### Admin — Transactions List
> `http://localhost:8080/transactions` *(logged in as admin)*

![Admin Transactions](<img width="1919" height="856" alt="Screenshot 2026-04-06 150452" src="https://github.com/user-attachments/assets/a0fa322f-ab26-4a6f-9af2-461c321b2b2c" />

)

Admin sees all transactions with **Edit** and **Delete** buttons visible.

---

### Admin — New Transaction Form
> `http://localhost:8080/transactions/new` *(logged in as admin)*

![New Transaction](<img width="1919" height="833" alt="Screenshot 2026-04-06 150511" src="https://github.com/user-attachments/assets/e3ac13dd-a9f1-4500-9578-acb28734b0ef" />

)

---

### Admin — User Management
> `http://localhost:8080/users` *(Admin only)*

![User Management](<img width="1916" height="484" alt="Screenshot 2026-04-06 150536" src="https://github.com/user-attachments/assets/6037bb63-d0da-450d-b483-fc2294b22210" />

)

Only admins can access this page. It shows all users with their role, status, and action buttons.

---

### Viewer Dashboard
> `http://localhost:8080/dashboard` *(logged in as viewer)*

![Viewer Dashboard](<img width="1904" height="740" alt="Screenshot 2026-04-06 143028" src="https://github.com/user-attachments/assets/feebbe51-ed65-475c-8330-527a00a7e30d" />

)

Viewer sees the same summary cards and recent transactions but:
- Monthly Trend section is **hidden**
- No **+ New Transaction** button
- No access to `/users` page

---

### Viewer — Transactions (Read Only)
> `http://localhost:8080/transactions` *(logged in as viewer)*

![Viewer Transactions](<img width="1910" height="828" alt="Screenshot 2026-04-06 143110" src="https://github.com/user-attachments/assets/ecc606c6-2e7d-429e-a24d-949164ad824e" />

)

Edit and Delete buttons are **not rendered** for the Viewer role.

---

## 🚀 Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Web Layer | Spring MVC |
| View Engine | Thymeleaf 3.1 + Security Dialect |
| Security | Spring Security 6 |
| Persistence | Spring Data JPA + Hibernate |
| Database | H2 In-Memory |
| Validation | Jakarta Bean Validation |
| Boilerplate | Lombok |
| Build Tool | Maven |

---

## 📁 Project Structure

```
finance-dashboard/
├── src/main/java/com/finance/
│   ├── config/
│   │   ├── DataInitializer.java       # Seeds demo users & transactions on startup
│   │   ├── PasswordEncoderConfig.java # BCrypt bean (separated to avoid circular dep)
│   │   └── SecurityConfig.java        # Spring Security rules, form login, logout
│   ├── controller/
│   │   ├── AuthController.java        # GET /login
│   │   ├── DashboardController.java   # GET /dashboard
│   │   ├── TransactionController.java # CRUD /transactions
│   │   └── UserController.java        # CRUD /users (Admin only)
│   ├── dto/
│   │   ├── DashboardSummaryDTO.java   # Aggregated summary data
│   │   ├── TransactionFilterDTO.java  # Filter + pagination params
│   │   └── UserRegistrationDTO.java   # User creation form model
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java
│   │   └── ResourceNotFoundException.java
│   ├── model/
│   │   ├── Role.java                  # Enum: VIEWER, ANALYST, ADMIN
│   │   ├── Transaction.java           # Financial record entity
│   │   ├── TransactionType.java       # Enum: INCOME, EXPENSE
│   │   └── User.java                  # Implements UserDetails
│   ├── repository/
│   │   ├── TransactionRepository.java # JPA queries + filters
│   │   └── UserRepository.java
│   └── service/
│       ├── DashboardService.java      # Aggregation logic (monthly trend in Java)
│       ├── TransactionService.java    # CRUD + soft delete
│       └── UserService.java           # Implements UserDetailsService
├── src/main/resources/
│   ├── templates/
│   │   ├── auth/login.html
│   │   ├── dashboard/index.html
│   │   ├── transactions/list.html
│   │   ├── transactions/form.html
│   │   ├── users/list.html
│   │   ├── users/form.html
│   │   ├── error/generic.html
│   │   └── fragments/layout.html      # Navbar + flash messages
│   ├── static/css/style.css
│   └── application.properties
└── pom.xml
```

---

## 🔐 Role-Based Access Control

| Feature | VIEWER | ANALYST | ADMIN |
|---|:---:|:---:|:---:|
| View Dashboard | ✅ | ✅ | ✅ |
| View Transactions | ✅ | ✅ | ✅ |
| Monthly Trend (Dashboard) | ❌ | ✅ | ✅ |
| Create Transaction | ❌ | ✅ | ✅ |
| Edit Transaction | ❌ | ✅ | ✅ |
| Delete Transaction (soft) | ❌ | ❌ | ✅ |
| View Users Page | ❌ | ❌ | ✅ |
| Create / Manage Users | ❌ | ❌ | ✅ |
| Activate / Deactivate User | ❌ | ❌ | ✅ |

Access control is enforced at **three levels**:
1. **`SecurityConfig`** — URL-level rules via `authorizeHttpRequests`
2. **`@PreAuthorize`** — method-level guards on controller actions
3. **Thymeleaf `sec:authorize`** — UI elements hidden/shown per role

---

## ✨ Features

### 1. User & Role Management
- Create users with `VIEWER`, `ANALYST`, or `ADMIN` roles
- Activate / Deactivate users (locked accounts can't log in)
- BCrypt password hashing
- Spring Security form-based login with CSRF protection

### 2. Financial Records (Transactions)
- Fields: Amount, Type (INCOME/EXPENSE), Category, Date, Description
- Full CRUD with role-based restrictions
- **Soft delete** — records are flagged `deleted=true`, never physically removed (audit-safe)
- Paginated listing (10 per page)
- Filtering by Type, Category, Date From, Date To

### 3. Dashboard Summary APIs (MVC endpoints)
- **Total Income** — sum of all active INCOME transactions
- **Total Expenses** — sum of all active EXPENSE transactions
- **Net Balance** — Income − Expenses
- **Total Transaction Count**
- **Income by Category** — grouped breakdown
- **Expense by Category** — grouped breakdown
- **Monthly Net Trend** — per-month net calculated in Java (DB-agnostic)
- **Recent 5 Transactions** widget

### 4. Validation & Error Handling
- Bean Validation (`@NotBlank`, `@NotNull`, `@DecimalMin`, `@Email`, `@Size`)
- Inline field errors in all forms
- `GlobalExceptionHandler` covers: 404 Not Found, 403 Access Denied, 400 Bad Input, 500 Unexpected
- Flash messages for success/error feedback after redirects

### 5. Security
- Spring Security 6 form login
- CSRF tokens on all POST forms
- Session invalidation on logout
- `isAccountNonLocked()` tied to `active` field — deactivated users cannot log in
- `@Lazy` injection to break SecurityConfig ↔ UserService circular dependency

---

## ⚙️ Setup & Running

### Prerequisites
- Java 17+
- Maven 3.8+

### Run

```bash
# Clone the repository
git clone https://github.com/your-username/finance-dashboard.git
cd finance-dashboard

# Build and run
mvn clean install
mvn spring-boot:run
```

### Access

| URL | Description |
|---|---|
| `http://localhost:8080` | Redirects to dashboard (login required) |
| `http://localhost:8080/login` | Login page |
| `http://localhost:8080/dashboard` | Main dashboard |
| `http://localhost:8080/transactions` | Transaction list |
| `http://localhost:8080/users` | User management (Admin only) |
| `http://localhost:8080/h2-console` | H2 DB console (dev only) |

### H2 Console Connection

```
JDBC URL:  jdbc:h2:mem:financedb
User Name: sa
Password:  (leave empty)
```

> ⚠️ The app must be running to connect — H2 in-memory DB only exists during runtime.

---

## 🌱 Demo Data

The `DataInitializer` seeds the following automatically on every startup:

### Users

| Username | Password | Role |
|---|---|---|
| admin | admin123 | ADMIN |
| analyst | analyst123 | ANALYST |
| viewer | viewer123 | VIEWER |

### Sample Transactions (8 records)

| Category | Type | Amount |
|---|---|---|
| Salary | INCOME | ₹5,000 |
| Rent | EXPENSE | ₹1,200 |
| Freelance | INCOME | ₹800 |
| Utilities | EXPENSE | ₹250 |
| Salary (last month) | INCOME | ₹3,500 |
| Groceries | EXPENSE | ₹450 |
| Investment | INCOME | ₹1,500 |
| Travel | EXPENSE | ₹300 |

---

## 🏗️ Architecture Decisions & Assumptions

### Why Spring MVC + Thymeleaf instead of REST + React?
Spring Security's CSRF protection, form-login, and session management integrate natively with Thymeleaf. The `sec:authorize` dialect renders role-based UI without a separate frontend build step. A REST API layer can be added on top of the same services later without restructuring.

### Why H2 in-memory?
This is an assessment project. H2 requires zero setup and the schema is recreated cleanly on every restart via `ddl-auto=create-drop`. Switching to MySQL or PostgreSQL only requires changing `application.properties` and adding the driver dependency.

### Monthly Trend in Java, not SQL
H2 is strict about `GROUP BY` — computed SELECT expressions must appear verbatim in the GROUP BY clause, which JPQL's `YEAR()`/`MONTH()` functions don't satisfy. The trend aggregation was moved to `DashboardService.buildMonthlyTrend()` using Java streams and `LocalDate`, making it fully DB-agnostic.

### Soft Delete
Financial records should never be hard-deleted — they represent real money movements. The `deleted` flag preserves the audit trail while hiding records from normal views.

### Circular Dependency Resolution
`SecurityConfig` needs `UserService` (for `UserDetailsService`), and `UserService` needs `PasswordEncoder` (defined in `SecurityConfig`). Resolved by:
1. Extracting `PasswordEncoder` into its own `PasswordEncoderConfig` class
2. Using `@Lazy` on the `UserService` injection in `SecurityConfig`

---

## 📦 Dependencies (pom.xml highlights)

```xml
spring-boot-starter-web          <!-- Spring MVC -->
spring-boot-starter-thymeleaf    <!-- Server-side templating -->
spring-boot-starter-security     <!-- Authentication + Authorization -->
thymeleaf-extras-springsecurity6 <!-- sec:authorize in templates -->
spring-boot-starter-data-jpa     <!-- JPA + Hibernate -->
spring-boot-starter-validation   <!-- Bean Validation -->
h2                               <!-- In-memory database -->
lombok                           <!-- Boilerplate reduction -->
spring-boot-devtools             <!-- Hot reload in dev -->
```

---

## 🔮 Possible Enhancements (Not Implemented)

- Export transactions to CSV/PDF
- REST API layer for mobile/frontend integration
- JWT-based stateless authentication
- Switch to PostgreSQL for production
- Unit and integration tests (JUnit 5 + MockMvc)
- Rate limiting on login endpoint
- Audit log table (who changed what and when)
- Email notifications on large transactions

---

## 📄 License

This project is submitted as an assessment. All rights reserved.
