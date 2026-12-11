# Library Management System (Java Desktop Application)

A Java Swing + MySQL desktop application. It is **not a website**.

## Features
- Admin login
- Dashboard with book, student, issued and overdue counts
- Add, view, update, delete and search books
- Add, view, update and delete students
- Issue books with due dates and availability checks
- Return books and automatically update available quantity
- MySQL persistence using JDBC
- OOP model classes (`User`, `Admin`, `Student`, `Book`, `IssueRecord`)

## Requirements
- JDK 17 or newer (JDK 27 is suitable)
- MySQL Server 8.x
- VS Code with Extension Pack for Java
- Maven (or use the Maven wrapper if you add one)

## 1. Create the database
1. Start MySQL.
2. Open MySQL Workbench or the MySQL command line.
3. Run the complete script in `database/library_db.sql`.

The script creates `library_db`, its tables, and a default admin account:
- Username: `admin`
- Password: `admin123`

**Change the default password before using this application outside a classroom/demo environment.**
Passwords are stored as SHA-256 hashes for this educational project. For a production system, use a dedicated password-hashing algorithm such as Argon2id or bcrypt.

## 2. Configure the database connection
Open `src/main/java/com/library/database/DBConnection.java` and change:
- `DB_URL` if your MySQL host/port/database differs
- `DB_USER`
- `DB_PASSWORD`

The default settings are:
- URL: `jdbc:mysql://localhost:3306/library_db`
- User: `root`
- Password: empty

## 3. Run in VS Code
1. Extract the ZIP.
2. Open the `LibraryManagementSystem` folder in VS Code.
3. Make sure Java and Maven extensions are installed.
4. Open the integrated terminal in the project folder.
5. Run:

```bash
mvn clean compile
mvn exec:java
```

If Maven is not installed, install Maven or import the project using VS Code's Java/Maven support. The MySQL JDBC driver is downloaded automatically by Maven.

## 4. Run from a terminal
```bash
mvn clean compile exec:java
```

## Project structure
```text
LibraryManagementSystem/
├── database/
│   └── library_db.sql
├── src/main/java/com/library/
│   ├── Main.java
│   ├── database/DBConnection.java
│   ├── model/
│   ├── dao/
│   └── gui/
├── pom.xml
└── README.md
```

## Notes
- The app starts with the Admin Login window.
- Issue Book checks the student and book IDs, and refuses to issue when no copies are available.
- Return Book only returns an active issue record and increases the available count.
- Deleting a student or book that has borrowing history is prevented by database foreign keys.
- Use the database script's sample records to test the system.
