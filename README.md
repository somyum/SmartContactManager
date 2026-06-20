# 📄 SCM Smart Contract Manager

A full-stack **Smart Contract Management System** built to demonstrate core CRUD operations with a clean REST API backend and an interactive React frontend. Contracts can be created, tracked through their lifecycle, updated, and deleted — all persisted in a PostgreSQL database.

---

## 🚀 Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java, Spring Boot |
| Frontend | React |
| Database | PostgreSQL |
| API Style | RESTful |

---

## ✨ Features

- **Create Contracts** — Add new smart contracts with relevant metadata
- **View Contracts** — Fetch all contracts or retrieve a specific one by ID
- **Update Contracts** — Edit contract details at any point
- **Delete Contracts** — Remove contracts from the system
- **Track Contract Status** — Monitor contracts through their lifecycle stages (e.g. Draft → Active → Expired)

---

## 🗂️ Project Structure

```
scm-smart-contract-manager/
│
├── backend/
│   ├── src/main/java/
│   │   ├── controller/       # REST API endpoints
│   │   ├── service/          # Business logic
│   │   ├── repository/       # JPA / DB layer
│   │   └── model/            # Entity classes
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
│
└── frontend/
    ├── src/
    │   ├── components/       # Reusable UI components
    │   ├── pages/            # Page-level views
    │   └── services/         # API call handlers
    ├── public/
    └── package.json
```

---

## ⚙️ Getting Started

### Prerequisites

- Java 21+
- Node.js 18+
- PostgreSQL
- Maven

---

### 1. Clone the Repository

```bash
git clone https://github.com/your-username/scm-smart-contract-manager.git
cd scm-smart-contract-manager
```

---

### 2. Set Up the Database

Create a PostgreSQL database:

```sql
CREATE DATABASE scm_db;
```

---

### 3. Configure the Backend

Update `backend/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/scm_db
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

---

### 4. Run the Backend

```bash
cd backend
mvn spring-boot:run
```

Backend runs at `http://localhost:8080`

---

### 5. Run the Frontend

```bash
cd frontend
npm install
npm start
```

Frontend runs at `http://localhost:3000`

---

## 🔌 API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/contracts` | Get all contracts |
| `GET` | `/api/contracts/{id}` | Get a contract by ID |
| `POST` | `/api/contracts` | Create a new contract |
| `PUT` | `/api/contracts/{id}` | Update a contract |
| `DELETE` | `/api/contracts/{id}` | Delete a contract |

---

## 📋 Contract Lifecycle

```
Draft  →  Active  →  Expired
             ↓
          Terminated
```

---

## 🧠 What I Learned

- Building a layered Spring Boot application (Controller → Service → Repository)
- Designing and integrating a PostgreSQL schema with Spring Data JPA
- Connecting a React frontend to a REST API
- Implementing full CRUD with proper HTTP methods and status codes
- Managing entity state transitions (contract lifecycle)

---

## 📌 Future Improvements

- [ ] JWT-based authentication
- [ ] Role-based access (Admin / Viewer)
- [ ] Contract expiry notifications
- [ ] Export contracts as PDF
- [ ] Search and filter contracts

---

## 👩‍💻 Author

**Pallavi Pandey**
B.Tech CSE  — Jamia Hamdard University
