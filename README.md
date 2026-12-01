<h1 align="center">🏨 EvalsResort Management System</h1>

<p align="center">
  <img src="https://img.shields.io/badge/Java_11-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 11" />
  <img src="https://img.shields.io/badge/Java_Swing-007396?style=for-the-badge&logo=java&logoColor=white" alt="Swing" />
  <img src="https://img.shields.io/badge/MySQL-00000F?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL" />
  <img src="https://img.shields.io/badge/JFreeChart-333333?style=for-the-badge" alt="JFreeChart" />
</p>

<p align="center">
  <strong>EvalsResort</strong> is a comprehensive Java desktop application designed to manage hotel, restaurant, housekeeping, maintenance, and HR operations. It features departmental dashboards, complex relational data handling, and dynamic reporting.
</p>

> *Note: This was developed as an academic group project. The section below details the specific modules and architectural components I personally implemented.*

---

## 👨‍💻 My Contributions & Team Collaboration

This was a collaborative group project (4 active contributors). To ensure clarity, here is a breakdown of my specific contributions versus the team's work:

**Modules I Personally Developed:**
- **Foundational Architecture:** Designed the initial project structure, package foundation, and initial database schema. Collaborated with team members on subsequent database extensions and integration.
- **Marketing, Sales & Analytics GUI:** Developed the Swing presentation layer for the Marketing, Sales, and Analytics modules, including dashboards, revenue summaries, package analysis, and reservation reporting.
- **Human Resources GUI:** Developed the employee management, payroll, attendance, and training interfaces.
- **Data Visualization:** Developed the `util/LineChart` and graph utilities using **JFreeChart** to render business analytics dashboards.

**Team Contributions (Built by other members):**
- Front Office (Guest check-in, room allocation).
- Restaurant & Bar Billing workflows (located in `src/GUI/Resturant`).
- Housekeeping and Maintenance scheduling.
- Core JDBC execution logic and backend DTO mapping.

---

## 📖 Overview

**EvalsResort** is a monolithic Java Swing desktop application built to streamline resort operations. It relies on a centralized MySQL data access layer to handle intricate workflows, from front-office guest check-ins and restaurant billing to HR payroll and maintenance scheduling. 

The application utilizes JasperReports for invoice generation and JFreeChart for business analytics dashboards.

## ✨ System Features

### 📊 Marketing, Sales & Analytics (My Contribution)
- Developed Swing interfaces for sales dashboards, revenue summaries, package analysis, and reservation reporting.
- Implemented dynamic visualizations, including **bar charts for comparing top-selling food and beverage items**, and **line charts for visualizing revenue trends over time**.

### 👥 Human Resources (My Contribution)
- Built interfaces for employee records, positions, and departments.
- Developed UI workflows for payroll tracking, attendance, and training programs.

### 🍽️ Restaurant & Operations (Team Contribution)
- End-to-end restaurant reservation workflow (tables, meals, payment, billing).
- Guest check-in/check-out, room allocation, and availability tracking.
- Housekeeping, laundry, and maintenance request scheduling.

## 🛠️ Technology Stack

| Category | Technologies |
| :--- | :--- |
| **Language** | Java 11 |
| **UI Framework** | Java Swing, NetBeans GUI Builder, FlatLaf 3.4.1 |
| **Database** | MySQL 8.x, JDBC |
| **Reporting/Charts**| JasperReports 6.20, JFreeChart 1.5.3 |
| **Build Tool** | Apache Ant (NetBeans) |

## 📸 System Showcase

| Sales Dashboard | HR Management |
| :---: | :---: |
| <img src="assets/marketing-sales-sales.png" width="400" alt="Sales"> | <img src="assets/hr-employee-management.png" width="400" alt="HR"> |

| Payroll Management | Analytics Charts |
| :---: | :---: |
| <img src="assets/accounts-payroll.png" width="400" alt="Payroll"> | <img src="assets/marketing-sales-popular-packages.png" width="400" alt="Analytics"> |

## 🗄️ Database Schema

The application uses a relational MySQL database (`sadfinalproject`) containing multiple interconnected tables and many-to-many relationships. 

**Core Domains:**
- **Front Office:** `guest`, `rooms`, `rooms_has_guest`, `package`
- **Restaurant:** `restaurant_reservations`, `restaurant_table`, `food_list`, `bar_invoice`
- **HR & Staff:** `worker`, `position`, `department`, `payroll_records`, `training_program`
- **Operations:** `maintenance`, `maintenance_request`, `attendance`

**Entity-Relationship Diagram (Quadrants):**
*(Click each quadrant to view in full size)*
<p align="center">
  <a href="assets/er-diagram-left-top.png"><img src="assets/er-diagram-left-top.png" width="49%" alt="ER Diagram Left Top"></a>
  <a href="assets/er-diagram-right-top.png"><img src="assets/er-diagram-right-top.png" width="49%" alt="ER Diagram Right Top"></a>
</p>
<p align="center">
  <a href="assets/er-diagram-left-bottom.png"><img src="assets/er-diagram-left-bottom.png" width="49%" alt="ER Diagram Left Bottom"></a>
  <a href="assets/er-diagram-right-bottom.png"><img src="assets/er-diagram-right-bottom.png" width="49%" alt="ER Diagram Right Bottom"></a>
</p>

## 🏗️ System Architecture & Project Structure

The project follows a **monolithic Java Swing desktop architecture**. Departmental GUI components interact with a centralized JDBC utility to retrieve or update records. DTOs (Data Transfer Objects) represent database records and facilitate data transfer between the data access and presentation components.

| Architecture Diagram | Project Structure |
| :---: | :---: |
| <img src="assets/architecture-diagram.png" width="380" alt="Architecture Diagram"> | <img src="assets/project-structure.png" width="250" alt="Project Structure"> |

- **`src/GUI`**: Swing views organized by department (AccountsOffice, FrontOffice, HumanresourcesOffice, MarketingAndSale, Resturant, etc.).
- **`src/dto`**: Data Transfer Objects used to represent database records and transfer data between application components.
- **`src/util`**: Shared utility classes, including database connectivity, chart generation, and application-wide helper functions.
- **`src/other/tools`**: Custom UI components and utilities.

## ⚙️ Setup & Installation

### Prerequisites
- **JDK 11** (tested environment).
- **MySQL Server 8.x**.
- **NetBeans IDE** (or Apache Ant installed).
- All required JAR dependencies (JFreeChart, JasperReports, JDBC) are bundled in the project's `lib` folder.

### 1. Database Setup
1. Open your MySQL client (e.g., MySQL Workbench, phpMyAdmin).
2. Create a new database named `sadfinalproject`.
3. Import the `sadfinalproject.sql` file located in the root of this repository to generate the necessary tables and sample data. *(Alternatively, you can use the `assets/SADFinalProject.mwb` file to forward-engineer the schema).*

### 2. Configuration
1. Open the project in NetBeans.
2. Navigate to the centralized database utility (e.g., `util/MySQL.java`).
3. Update the database connection credentials (`hostname`, `port`, `database name`, `username`, `password`) to match your local MySQL setup.

### 3. Build and Run
1. Clean and Build the project using Apache Ant.
2. Run the application by executing the main class: **`GUI.General.SignIn`**.

## 🚀 Known Limitations & Future Enhancements

*(Note: As an academic group project, the following production-level improvements were identified for future iterations).*
- [ ] **Security:** Remove hardcoded database credentials from the source code and use a configuration file.
- [ ] **Security:** Implement Prepared Statements to prevent SQL injection.
- [ ] **Security:** Implement secure password hashing, strengthen role-based access control, and improve authentication-state management.
- [ ] **Architecture:** Improve separation of concerns by introducing dedicated service classes between presentation and data access components.
- [ ] **Architecture:** Wrap critical transactions (like reservations and billing) to ensure rollback capability.
- [ ] **Testing:** Add JUnit tests for data access and reporting workflows.

## 👨‍💻 Author

**Himansu Nethsara Ranasinghe**
- 🎓 BSc (Hons) Software Engineering Undergraduate (JIAT / BCU)
- 🔗 [LinkedIn](https://www.linkedin.com/in/himansu-nethsara/)
- 🐙 [GitHub](https://github.com/HimansuNethsara)