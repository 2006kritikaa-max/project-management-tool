# 🗂 Project Management Tool — Java (OOP)

**Submitted by:** Kritika & Team  
**Tech Stack:** Java 11 · Java Swing · MySQL · JDBC · Maven · JUnit

---

## 📁 Project Structure

```
ProjectManagementTool/
├── pom.xml                            ← Maven build file
├── database/
│   └── schema.sql                     ← MySQL schema + sample data
└── src/
    ├── main/java/com/pmt/
    │   ├── Main.java                  ← Entry point
    │   ├── model/
    │   │   ├── User.java
    │   │   ├── Project.java
    │   │   ├── Task.java
    │   │   └── Comment.java
    │   ├── dao/
    │   │   ├── UserDAO.java
    │   │   ├── ProjectDAO.java
    │   │   ├── TaskDAO.java
    │   │   └── CommentDAO.java
    │   ├── ui/
    │   │   ├── LoginFrame.java
    │   │   ├── MainFrame.java
    │   │   ├── ProjectDialog.java
    │   │   ├── TaskDialog.java
    │   │   └── CommentDialog.java
    │   └── util/
    │       └── DBConnection.java
    └── test/java/com/pmt/
        └── ModelTest.java             ← JUnit unit tests
```

---

## 🗄️ System Architecture

```
┌─────────────────────────────────────────┐
│        Presentation Layer               │
│   LoginFrame / MainFrame / Dialogs      │
│            (Java Swing)                 │
├─────────────────────────────────────────┤
│         Business Logic Layer            │
│   User / Project / Task / Comment       │
│        (Model + DAO classes)            │
├─────────────────────────────────────────┤
│           Data Layer                    │
│   DBConnection + JDBC PreparedStatement │
│            (MySQL 8.x)                  │
└─────────────────────────────────────────┘
```

---

## ⚙️ Prerequisites

| Tool        | Version  |
|-------------|----------|
| Java JDK    | 11+      |
| Maven       | 3.6+     |
| MySQL       | 8.x      |

---

## 🚀 Setup & Run

### Step 1 — Configure MySQL

```bash
# Login to MySQL
mysql -u root -p

# Run the schema file
source /path/to/database/schema.sql
```

### Step 2 — Update DB Credentials

Edit `src/main/java/com/pmt/util/DBConnection.java`:

```java
private static final String URL      = "jdbc:mysql://localhost:3306/project_management_db";
private static final String USER     = "root";
private static final String PASSWORD = "YOUR_PASSWORD_HERE";
```

### Step 3 — Build with Maven

```bash
cd ProjectManagementTool
mvn clean package
```

This creates: `target/ProjectManagementTool.jar`

### Step 4 — Run the Application

```bash
java -jar target/ProjectManagementTool.jar
```

Or run directly from IDE by executing `com.pmt.Main`.

---

## 🧪 Run Tests

```bash
mvn test
```

Tests cover:
- `User` model — creation, setters, role enum, toString
- `Task` model — creation, status transitions, priority values, toString

---

## 🔐 Default Login Credentials

| Username | Password  | Role      |
|----------|-----------|-----------|
| admin    | admin123  | ADMIN     |
| kritika  | pass123   | MANAGER   |
| dev1     | pass123   | DEVELOPER |

---

## ✅ Features

| Feature                  | Description                                    |
|--------------------------|------------------------------------------------|
| Login Authentication     | Username + password verified against DB        |
| Project Management       | Create, view, edit, delete projects            |
| Task Assignment          | Assign tasks to users with priority & due date |
| Progress Tracking        | Update task status (TODO → IN_PROGRESS → DONE) |
| Team Collaboration       | Post comments on tasks                         |
| Role-Based Views         | ADMIN sees all; MANAGER/DEV see own data       |
| GUI Interface            | Dark-themed Java Swing application             |

---

## 🧱 OOP Concepts Used

| Concept         | Where Applied                                        |
|-----------------|------------------------------------------------------|
| Encapsulation   | All model classes (private fields + getters/setters) |
| Inheritance     | All UI frames extend `JFrame` / `JDialog`            |
| Abstraction     | DAO layer hides SQL from UI                          |
| Polymorphism    | Enum types (`Task.Status`, `User.Role`, etc.)        |

---

## 🔌 JDBC Implementation

- `DriverManager.getConnection()` via Singleton `DBConnection`
- All queries use `PreparedStatement` (prevents SQL injection)
- `ResultSet` mapped to model objects via helper methods
- `Statement.RETURN_GENERATED_KEYS` for auto-increment IDs

---

## 🚀 Future Enhancements

- [ ] Password hashing (BCrypt)
- [ ] Email notifications
- [ ] Cloud database (AWS RDS / PlanetScale)
- [ ] Progress bar / Gantt chart view
- [ ] Mobile companion app
- [ ] REST API backend

---

## 👥 Team

Developed by **Kritika & Team** as part of Java (OOP) coursework.
