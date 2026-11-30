# 🏡 RentEase – Smart Rental Property Management System

<p align="center">
  <img src="https://img.shields.io/badge/RentEase-Smart_Rental_Platform-7C3AED?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk" />
  <img src="https://img.shields.io/badge/Spring_Boot-Backend-6DB33F?style=for-the-badge&logo=springboot" />
  <img src="https://img.shields.io/badge/PostgreSQL-Database-4169E1?style=for-the-badge&logo=postgresql" />
</p>

<h3 align="center">A Modern Platform for Smarter Rental Property Management</h3>

<p align="center">
  RentEase simplifies property discovery, rental applications, digital lease management,
  billing, payments and maintenance operations through one centralized platform.
</p>

<p align="center">
  <a href="#overview">Overview</a> •
  <a href="#key-features">Features</a> •
  <a href="#user-roles">User Roles</a> •
  <a href="#technology-stack">Technology</a> •
  <a href="#application-screenshots">Screenshots</a> •
  <a href="#installation-and-setup">Installation</a>
</p>

---

## 📌 1. Project Overview

**RentEase – Smart Rental Property Management System** is a full-stack web application developed to simplify and digitize traditional rental property management operations.

Traditional rental management often involves manual paperwork, phone calls, spreadsheets and disconnected communication between tenants and property owners.

RentEase provides a centralized digital platform where tenants can explore properties, submit rental applications, manage leases, view bills, track payments and submit maintenance requests.

Property owners and managers can manage properties, monitor rental activities and handle tenant-related operations, while administrators oversee the overall platform.

### 🎯 Project Objectives

- Digitize traditional rental property management.
- Provide a centralized platform for tenants and property owners.
- Simplify property discovery and rental applications.
- Maintain digital lease agreements.
- Organize rent billing and payment records.
- Improve maintenance request management.
- Provide role-based access and secure user authentication.

---

## ✨ 2. Key Features

### 🏠 Property Management
- Add, update and delete rental properties.
- Upload and manage property images.
- Display property information, location and rental prices.
- Manage property availability.
- Browse available rental properties.

### 📝 Rental Application Management
- Submit rental applications.
- View application details and status.
- Approve or reject applications.
- Maintain application history.
- Create lease agreements after application approval.

### 📄 Lease Management
- Create and manage digital lease agreements.
- View active and terminated leases.
- Maintain lease start and end dates.
- Manage rent and security deposit information.
- Download lease documents in PDF format.

### 💳 Billing and Payment Management
- Generate rental bills.
- Track monthly rental charges.
- Monitor payment status.
- Maintain billing and payment history.
- Generate downloadable payment receipts.

### 🔧 Maintenance Management
- Submit property maintenance requests.
- Assign maintenance tasks.
- Track maintenance progress.
- Update request status.
- Monitor completed maintenance activities.

### 🔔 Notification Management
- Receive application updates.
- View lease-related notifications.
- Receive billing and payment updates.
- Track maintenance notifications.
- Manage read and unread notifications.

---

## 👥 3. User Roles and Responsibilities

| User Role | Responsibilities |
|---|---|
| Admin | Manages users, platform activities and overall system operations. |
| Property Owner | Manages owned properties, rental activities and related information. |
| Property Manager | Handles assigned properties, tenant applications and property operations. |
| Tenant | Searches properties, submits applications, manages leases, views bills and payments. |

---

## 🛠️ 4. Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Java 21 |
| Backend Framework | Spring Boot |
| Frontend | HTML5, CSS3, JavaScript |
| Database | PostgreSQL |
| ORM Framework | Spring Data JPA, Hibernate |
| API Architecture | REST API |
| Security | Spring Security, BCrypt, JWT (where configured) |
| Build Tools | Maven, npm |
| Version Control | Git, GitHub |
| Development IDE | Eclipse, Visual Studio Code |
| API Testing | Postman |

---

## 📸 5. Application Screenshots

The following screenshots demonstrate the RentEase application's user interface, dashboards and major functionalities.

All screenshots are organized inside the `rentease-java/screenshots/` directory.

### 5.1 Home Page

The landing page introduces the RentEase platform and provides access to rental property discovery.

<p align="center">
  <img src="rentease-java/screenshots/home.png" width="850" alt="RentEase Home Page"/>
</p>

### 5.2 Home Page – Additional View

An additional view of the home interface and property discovery experience.

<p align="center">
  <img src="rentease-java/screenshots/home1.png" width="850" alt="RentEase Home Page Additional View"/>
</p>

### 5.3 User Registration – Create Account

The registration interface allows new users to create an account and access the platform.

<p align="center">
  <img src="rentease-java/screenshots/create account.png" width="850" alt="Create Account Registration Page"/>
</p>

### 5.4 User Dashboard

The user interface provides access to account information and available platform activities.

<p align="center">
  <img src="rentease-java/screenshots/user.png" width="850" alt="RentEase User Dashboard"/>
</p>

### 5.5 Tenant Dashboard

The tenant interface provides access to rental activities, property information and tenant-related operations.

<p align="center">
  <img src="rentease-java/screenshots/tenant.png" width="850" alt="RentEase Tenant Dashboard"/>
</p>

### 5.6 Property Owner Dashboard

The property owner interface provides an overview of owned properties and rental management activities.

<p align="center">
  <img src="rentease-java/screenshots/propertyowner.png" width="850" alt="Property Owner Dashboard"/>
</p>

### 5.7 Property Listings – View 1

Displays rental property information and available property listings.

<p align="center">
  <img src="rentease-java/screenshots/property1.png" width="850" alt="Property Listings View 1"/>
</p>

### 5.8 Property Listings – View 2

An additional property listing interface showing rental property details.

<p align="center">
  <img src="rentease-java/screenshots/property2.png" width="850" alt="Property Listings View 2"/>
</p>

### 5.9 Rental Booking and Applications

The booking application interface demonstrates the rental application process.

<p align="center">
  <img src="rentease-java/screenshots/booking app.png" width="850" alt="Rental Booking Application"/>
</p>

### 5.10 Lease Management

The lease management interface provides access to lease information and rental agreements.

<p align="center">
  <img src="rentease-java/screenshots/leases.png" width="850" alt="Lease Management Dashboard"/>
</p>

### 5.11 Billing Management

The billing interface provides access to rental bills and payment-related information.

<p align="center">
  <img src="rentease-java/screenshots/billing.png" width="850" alt="Billing Management Dashboard"/>
</p>

### 5.12 Notification Management

The notification interface displays application updates and other rental-related notifications.

<p align="center">
  <img src="rentease-java/screenshots/notification.png" width="850" alt="Notification Management Dashboard"/>
</p>

---

## 🏗️ 6. System Architecture

RentEase follows a layered application architecture to maintain separation of responsibilities and improve maintainability.

### Architecture Flow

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
       +-------+-------+
       |       |       |
       v       v       v
  Controller Service Repository
                       |
                       v
                   Hibernate
                       |
                       v
                   PostgreSQL
```

### Architecture Components

| Component | Responsibility |
|---|---|
| Controller | Handles incoming HTTP requests and API responses. |
| Service | Implements application business logic. |
| Repository | Performs database operations. |
| Entity | Represents database tables and records. |
| DTO | Transfers data between application layers. |
| Security | Manages authentication and authorization. |
| Database | Stores application and user information. |

---

## 📂 7. Project Structure

```text
smart-rental-platform/
│
├── rentease-java/
│   │
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── ...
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
│   ├── screenshots/
│   │   ├── billing.png
│   │   ├── booking app.png
│   │   ├── create account.png
│   │   ├── home.png
│   │   ├── home1.png
│   │   ├── leases.png
│   │   ├── notification.png
│   │   ├── property1.png
│   │   ├── property2.png
│   │   ├── propertyowner.png
│   │   ├── tenant.png
│   │   └── user.png
│   │
│   └── pom.xml
│
└── README.md
```

---

## ⚙️ 8. Installation and Setup

### Prerequisites

Install the following software before running the project:

- Java Development Kit (JDK 21)
- PostgreSQL
- Apache Maven
- Node.js and npm
- Git
- Eclipse IDE or Visual Studio Code

### Step 1: Clone the Repository

```bash
git clone https://github.com/ChavanJay01/smart-rental-platform.git
```

Navigate to the project directory:

```bash
cd smart-rental-platform
```

### Step 2: Create PostgreSQL Database

Open PostgreSQL or pgAdmin and execute:

```sql
CREATE DATABASE rentease_db;
```

### Step 3: Configure Database Connection

Open `application.properties` and configure your database credentials:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/rentease_db
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Replace the username and password with your actual PostgreSQL credentials.

### Step 4: Run the Backend

Open the terminal:

```bash
cd rentease-java
```

Run the Spring Boot application:

```bash
mvn spring-boot:run
```

### Step 5: Run the Frontend

Open another terminal:

```bash
cd rentease-java/frontend
```

Install frontend dependencies:

```bash
npm install
```

Start the frontend development server:

```bash
npm run dev
```

Open the local URL displayed in the terminal.

---

## 🔐 9. Security Implementation

RentEase incorporates security mechanisms to protect user information and control application access.

- Role-based access control.
- Secure password hashing using BCrypt.
- User authentication and authorization.
- Protected application endpoints.
- Input validation.
- Controlled access to user-specific information.

---

## 🚀 10. Future Enhancements

The following enhancements can further improve the RentEase platform:

- Online payment gateway integration.
- Email and SMS notification services.
- Advanced property search and filtering.
- Analytics and reporting dashboards.
- Digital signature integration.
- Cloud deployment.
- Automated CI/CD pipeline.
- Dedicated mobile application.

---

## 🎓 11. Academic Project Information

| Field | Details |
|---|---|
| Project Name | RentEase |
| Project Title | Smart Rental Property Management System |
| Project Type | Full-Stack Web Application |
| Academic Program | Master of Computer Applications (MCA) |
| Domain | Software Development |
| Backend | Java, Spring Boot |
| Frontend | HTML, CSS, JavaScript |
| Database | PostgreSQL |

---

## 👨‍💻 12. Developer Information

### Jay Chavan

**Java Developer | Software Development Enthusiast**

<p>
  <a href="https://github.com/ChavanJay01">
    <img src="https://img.shields.io/badge/GitHub-ChavanJay01-181717?style=for-the-badge&logo=github" />
  </a>
  <a href="https://www.linkedin.com/in/jay-chavan-06235b380">
    <img src="https://img.shields.io/badge/LinkedIn-Jay_Chavan-0A66C2?style=for-the-badge&logo=linkedin" />
  </a>
</p>

---

## 📜 13. License

This project is developed for academic and educational purposes.

---

<p align="center">
  <b>RentEase – Simplifying Rental Property Management.</b>
  <br/>
  Designed and Developed with ❤️
</p>
