<h1 align="center">🏨 EvalsResort Management System</h1>

<p align="center">
  <img src="https://img.shields.io/badge/Java_11-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 11" />
  <img src="https://img.shields.io/badge/Java_Swing-007396?style=for-the-badge&logo=java&logoColor=white" alt="Swing" />
  <img src="https://img.shields.io/badge/MySQL-00000F?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL" />
  <img src="https://img.shields.io/badge/JFreeChart-333333?style=for-the-badge" alt="JFreeChart" />
</p>

<p align="center">
  <strong>EvalsResort</strong> is a comprehensive Java desktop ERP application designed to manage hotel, restaurant, housekeeping, maintenance, and HR operations. It features departmental dashboards, complex relational data handling, and dynamic reporting.
</p>

> *Note: This was developed as an academic group project. The section below details the specific modules and architectural components I personally implemented.*

---

## 👨‍💻 My Contributions & Team Collaboration

This was a collaborative group project (4 active contributors). To ensure clarity, here is a breakdown of my specific contributions versus the team's work:

**Modules I Personally Developed:**
- **Foundational Architecture:** Designed the initial project skeleton, database schema, and package structure that the team used as the baseline.
- **Marketing, Sales & Analytics GUI:** Built the complete Swing user interface for the Sales module.
- **Human Resources & Accounts GUI:** Built the employee management, payroll, and attendance interfaces.
- **Data Visualization:** Developed the entire `util/LineChart` and graph utilities using **JFreeChart** to render business analytics dashboards.

**Team Contributions (Built by other members):**
- Front Office (Guest check-in, room allocation).
- Restaurant & Bar Billing workflows.
- Housekeeping and Maintenance scheduling.
- Core JDBC execution logic and backend DTO mapping.

---

## 📖 Overview

**EvalsResort** is a monolithic Java Swing desktop application built to streamline resort operations. It relies on a centralized MySQL data access layer to handle intricate workflows, from front-office guest check-ins and restaurant billing to HR payroll and maintenance scheduling. 

The application utilizes JasperReports for invoice generation and JFreeChart for business analytics dashboards.

## ✨ System Features

### 📊 Marketing, Sales & Analytics (My Contribution)
- Comprehensive sales dashboards summarizing revenue and operations.
- Analyzed popular packages and reservation summaries.
- Dynamic bar and line charts to track top-selling food, drinks, and departmental performance.

### 👥 Human Resources & Accounts (My Contribution)
- Managed employee records, positions, and departments.
- Interfaces for payroll tracking, attendance, and training programs.
- Generated department and worker reports via JasperReports.

### 🍽️ Restaurant & Operations (Team Contribution)
- End-to-end restaurant reservation workflow (tables, meals, payment, billing).
- Guest check-in/check-out, room allocation, and availability tracking.
- Housekeeping, laundry, and maintenance request scheduling.

## 🛠️ Technology Stack

| Category | Technologies |
| :--- | :--- |
| **Language** | Java 11 |
| **UI Framework** | Java Swing, NetBeans GUI Builder, FlatLaf 3.4.1 |
| **Database** | MySQL 8.4, JDBC |
| **Reporting/Charts**| JasperReports 6.20, JFreeChart 1.5.3 |
| **Build Tool** | Apache Ant (NetBeans) |

## 🗄️ Database Schema

The application is backed by a massive relational MySQL database (`sadfinalproject`) utilizing numerous join tables for many-to-many relationships. 

**Core Domains:**
- **Front Office:** `guest`, `rooms`, `rooms_has_guest`, `package`
- **Restaurant:** `restaurant_reservations`, `restaurant_table`, `food_list`, `bar_invoice`
- **HR & Staff:** `worker`, `position`, `department`, `payroll_records`, `training_program`
- **Operations:** `maintenance`, `maintenance_request`, `attendance`

**Entity-Relationship Diagram (Quadrants):**
*(Hover or click to view the full schema)*
<p align="center">
  <img src="assets/er-diagram-left-top.png" width="49%" alt="ER Diagram Left Top">
  <img src="assets/er-diagram-right-top.png" width="49%" alt="ER Diagram Right Top">
</p>
<p align="center">
  <img src="assets/er-diagram-left-bottom.png" width="49%" alt="ER Diagram Left Bottom">
  <img src="assets/er-diagram-right-bottom.png" width="49%" alt="ER Diagram Right Bottom">
</p>

## 🏗️ System Architecture & Setup

The project is a **monolithic desktop application** utilizing a Swing MVC-style architecture:

1. **Presentation Layer:** `JFrame` and `JPanel` classes handle user interaction and layout.
2. **Data Access Layer:** A centralized `util/MySQL` class handles JDBC connections, executing SQL queries and mapping `ResultSet` objects to DTOs.
3. **Visualization:** `util/LineChart` and other graph utilities process data to render JFreeChart visualizations.
4. **Reporting:** Precompiled `.jasper` templates accept DTOs to generate PDF invoices.

### How to Run
1. Clone the repository to your local machine.
2. Open the project in NetBeans (or IntelliJ) using Apache Ant.
3. Update the database credentials in `util/MySQL.java` (or configuration file).
4. Build and run the main application file.

## 🚀 Known Limitations & Future Enhancements

*(Note: As an academic group project, the following production-level improvements were identified for future iterations).*
- [ ] **Security:** Remove hardcoded database credentials from `MySQL.java` and use a configuration file.
- [ ] **Security:** Implement Prepared Statements to prevent SQL injection.
- [ ] **Security:** Add real authentication, password hashing, and role-based authorization.
- [ ] **Architecture:** Wrap critical transactions (like reservations and billing) to ensure rollback capability.
- [ ] **Testing:** Add JUnit tests for data access and reporting workflows.

## 👨‍💻 Author

**Himansu Nethsara Ranasinghe**
- 🎓 BSc (Hons) Software Engineering Undergraduate (JIAT / BCU)
- 🔗 [LinkedIn](https://www.linkedin.com/in/himansu-nethsara/)
- 🐙 [GitHub](https://github.com/HimansuNethsara)