
# 🏡 RentEase — Smart Rental Property Management System

<p align="center">
  <img src="https://img.shields.io/badge/RentEase-Smart_Rental_Platform-7C3AED?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk" />
  <img src="https://img.shields.io/badge/Spring_Boot-Backend-6DB33F?style=for-the-badge&logo=springboot" />
  <img src="https://img.shields.io/badge/PostgreSQL-Database-4169E1?style=for-the-badge&logo=postgresql" />
</p>

<h3 align="center">
  A Modern Platform for Smarter Rental Property Management
</h3>

<p align="center">
  Simplifying property discovery, rental applications, digital leases,
  billing, payments and maintenance management.
</p>

<p align="center">
  <a href="#overview">Overview</a> •
  <a href="#features">Features</a> •
  <a href="#technology-stack">Tech Stack</a> •
  <a href="#screenshots">Screenshots</a> •
  <a href="#installation">Installation</a>
</p>

---

## 📌 Overview

RentEase is a full-stack Smart Rental Property Management System designed to digitize and simplify traditional rental operations.

The platform connects tenants, property owners, property managers and administrators through a centralized application.

It provides an integrated environment to discover rental properties, submit applications, manage leases, generate bills, track payments and handle maintenance requests.

### 🎯 Project Goals

- Digitalize rental property management.
- Simplify communication between tenants and property owners.
- Automate rental application workflows.
- Manage digital lease agreements.
- Track rent, bills and payments.
- Improve maintenance request handling.
- Provide secure role-based access.

---

## ✨ Features

### 🏠 Property Management
- Add, update and delete properties.
- Upload multiple property images.
- View property details and rental prices.
- Manage property availability.
- Browse available rental properties.

### 📝 Rental Applications
- Submit rental applications.
- Track application status.
- Approve or reject applications.
- Maintain application history.
- Create leases after approval.

### 📄 Lease Management
- Generate digital lease agreements.
- Manage active and terminated leases.
- Track lease dates.
- Manage rent and security deposits.
- Download lease agreements in PDF format.

### 💳 Billing & Payments
- Generate rental bills.
- Track monthly rent.
- Manage payment status.
- View billing history.
- Download payment receipts.

### 🔧 Maintenance Management
- Submit maintenance requests.
- Assign maintenance tasks.
- Track ticket progress.
- Update maintenance status.
- Monitor completed requests.

### 🔔 Notification Management
- Application notifications.
- Lease updates.
- Payment notifications.
- Maintenance updates.
- Read and unread notification tracking.

---

## 👥 User Roles

| Role | Responsibilities |
|---|---|
| Admin | Manage users and overall platform operations |
| Property Owner | Manage owned properties and rental activities |
| Property Manager | Manage assigned properties and tenant requests |
| Tenant | Browse properties, apply, manage leases and payments |

---

## 🛠️ Technology Stack

| Category | Technology |
|---|---|
| Backend | Java 21 |
| Framework | Spring Boot |
| Frontend | HTML, CSS, JavaScript |
| Frontend Framework | React (if used in the current build) |
| CSS Framework | Tailwind CSS |
| Database | PostgreSQL |
| ORM | Spring Data JPA, Hibernate |
| API | REST API |
| Security | Spring Security, BCrypt, JWT (where configured) |
| Build Tool | Maven, npm |
| Version Control | Git, GitHub |
| IDE | Eclipse, Visual Studio Code |
| API Testing | Postman |

---

## 📸 Screenshots

### 1. Home Page
Main landing page with property discovery and platform introduction.

![Home Page](screenshots/home.png)

### 2. User Registration
Registration interface for tenants and property owners.

![Registration](screenshots/register.png)

### 3. Property Listings
Property cards with images, prices, locations and availability.

![Properties](screenshots/properties.png)

### 4. Rental Applications
Review and manage tenant applications.

![Applications](screenshots/applications.png)

### 5. Lease Management
View active and terminated lease agreements.

![Leases](screenshots/leases.png)

### 6. Billing & Payments
Track rental bills and payment records.

![Billing](screenshots/billing.png)

### 7. Notifications
View rental, lease and maintenance notifications.

![Notifications](screenshots/notifications.png)

> Add your actual images inside the `screenshots` folder using the filenames shown above.

---

## 🏗️ System Architecture

```text
             USERS
               |
               v
          FRONTEND UI
               |
               v
           REST API
               |
               v
       SPRING BOOT BACKEND
               |
       -------------------
       |         |       |
       v         v       v
  Controller  Service Repository
                         |
                         v
                     Hibernate
                         |
                         v
                     PostgreSQL
```

### Architecture Layers

- **Controller:** Handles HTTP requests.
- **Service:** Implements business logic.
- **Repository:** Handles database operations.
- **Entity:** Represents database tables.
- **DTO:** Transfers application data.
- **Security:** Handles authentication and authorization.

---

## 📂 Project Structure

```text
smart-rental-platform/
│
├── rentease-java/
│   │
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── .../
│   │       │       ├── controller/
│   │       │       ├── service/
│   │       │       ├── repository/
│   │       │       ├── entity/
│   │       │       ├── dto/
│   │       │       ├── security/
│   │       │       └── config/
│   │       │
│   │       └── resources/
│   │           └── application.properties
│   │
│   ├── frontend/
│   │   ├── src/
│   │   ├── public/
│   │   ├── package.json
│   │   └── vite.config.js
│   │
│   └── pom.xml
│
├── screenshots/
│
└── README.md
```

---

## ⚙️ Installation

### Prerequisites

Install the following:

- Java JDK 21
- PostgreSQL
- Apache Maven
- Node.js and npm
- Git

### Step 1: Clone Repository

```bash
git clone https://github.com/ChavanJay01/smart-rental-platform.git
```

```bash
cd smart-rental-platform
```

### Step 2: Create PostgreSQL Database

```sql
CREATE DATABASE rentease_db;
```

### Step 3: Configure Database

Update your `application.properties` file:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/rentease_db
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

### Step 4: Run Backend

```bash
cd rentease-java
```

```bash
mvn spring-boot:run
```

### Step 5: Run Frontend

Open another terminal:

```bash
cd rentease-java/frontend
```

Install dependencies:

```bash
npm install
```

Start frontend:

```bash
npm run dev
```

Open the local URL displayed in your terminal.

---

## 🔐 Security

- Role-based authorization.
- Secure password hashing.
- Authentication and authorization.
- Protected application endpoints.
- Input validation.
- Controlled access to user information.

---

## 🚀 Future Enhancements

- Online payment gateway integration.
- Email and SMS notifications.
- Advanced property search.
- Analytics and reporting dashboard.
- Digital signature integration.
- Cloud deployment.
- Automated CI/CD pipeline.
- Mobile application support.

---

## 🎓 Academic Project Details

| Field | Details |
|---|---|
| Project Name | RentEase |
| Project Title | Smart Rental Property Management System |
| Project Type | Full-Stack Web Application |
| Domain | Software Development |
| Academic Program | MCA |
| Backend | Java, Spring Boot |
| Database | PostgreSQL |

---

## 👨‍💻 Developer

### Jay Chavan

Java Developer | Software Development Enthusiast

<p>
  <a href="https://github.com/ChavanJay01">
    <img src="https://img.shields.io/badge/GitHub-ChavanJay01-181717?style=for-the-badge&logo=github" />
  </a>
  <a href="https://www.linkedin.com/in/jay-chavan-06235b380">
    <img src="https://img.shields.io/badge/LinkedIn-Jay_Chavan-0A66C2?style=for-the-badge&logo=linkedin" />
  </a>
</p>

---

## 📜 License

This project is developed for academic and educational purposes.

---

<p align="center">
  <b>RentEase — Simplifying Rental Property Management.</b>
  <br>
  Designed and Developed with ❤️
</p>
