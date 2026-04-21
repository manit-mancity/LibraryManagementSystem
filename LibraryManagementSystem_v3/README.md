# 📖 Library Management System
### Java OOP + JDBC + MySQL | University Project

---

## 📁 Project Structure

```
LibraryManagementSystem/
│
├── library_db.sql              ← Run this in MySQL FIRST
│
└── src/
    ├── Main.java               ← Entry point (start here)
    │
    ├── model/                  ← Data classes (OOP models)
    │   ├── Book.java           ← Encapsulation: private fields + getters/setters
    │   ├── User.java           ← Abstraction: abstract class with abstract method
    │   ├── Member.java         ← Inheritance + Polymorphism: extends User
    │   └── Librarian.java      ← Inheritance + Polymorphism: extends User
    │
    ├── dao/                    ← Data Access Layer (JDBC SQL operations)
    │   ├── BookDAO.java        ← Interface (abstraction)
    │   ├── BookDAOImpl.java    ← Implements BookDAO with PreparedStatement
    │   ├── UserDAO.java        ← Interface for user DB operations
    │   └── UserDAOImpl.java    ← Implements UserDAO
    │
    ├── service/                ← Business Logic Layer
    │   ├── BookService.java    ← Validation + overloaded search methods
    │   └── AuthService.java    ← Login session management
    │
    ├── ui/                     ← Presentation Layer (Console UI)
    │   └── LibraryMenu.java    ← Full menu system with input handling
    │
    └── util/                   ← Utilities
        └── DBConnection.java   ← JDBC connection setup
```

---

## 🎓 OOP Concepts Used

| Concept         | Where Applied                                      |
|-----------------|----------------------------------------------------|
| Encapsulation   | `Book.java`, `User.java` — private fields + getters/setters |
| Abstraction     | `User.java` (abstract class), `BookDAO.java` (interface)     |
| Inheritance     | `Member extends User`, `Librarian extends User`              |
| Polymorphism    | `getRole()` override, `searchBooks()` overload in BookService |
| Collections     | `ArrayList<Book>` everywhere, `HashMap` in groupByGenre()     |

---

## 🏗️ Architecture (Layered)

```
  [User at Keyboard]
         ↓
  [UI Layer]         LibraryMenu.java  — reads input, shows output
         ↓
  [Service Layer]    BookService.java  — validates input, business rules
         ↓
  [DAO Layer]        BookDAOImpl.java  — PreparedStatement SQL queries
         ↓
  [Database]         MySQL library_db  — stores data permanently
```

---

## ⚙️ HOW TO RUN (Step-by-Step)

### Step 1 — Install Requirements
- Java JDK 17+ → https://adoptium.net
- MySQL Server 8.0+ → https://dev.mysql.com/downloads/
- MySQL JDBC Connector (JAR) → https://dev.mysql.com/downloads/connector/j/
  - Download the "Platform Independent" ZIP, extract `mysql-connector-j-x.x.x.jar`

### Step 2 — Set Up the Database
1. Open MySQL Workbench or MySQL command line
2. Run the SQL script:
   ```sql
   SOURCE /path/to/library_db.sql;
   ```
   OR copy-paste the contents of `library_db.sql` into Workbench and execute it.
3. Verify with: `SELECT * FROM library_db.books;`

### Step 3 — Configure DB Credentials
Open `src/util/DBConnection.java` and update:
```java
private static final String DB_URL  = "jdbc:mysql://localhost:3306/library_db";
private static final String DB_USER = "root";      // ← Your MySQL username
private static final String DB_PASS = "root";      // ← Your MySQL password
```

### Step 4 — Compile and Run

#### Option A: Using Command Line (javac)
```bash
# Navigate to the src/ folder
cd LibraryManagementSystem/src

# Compile all Java files (replace JAR path with your actual path)
javac -cp ".;path/to/mysql-connector-j-x.x.x.jar" -d . \
    model/*.java dao/*.java service/*.java ui/*.java util/*.java Main.java

# Run the application
java -cp ".;path/to/mysql-connector-j-x.x.x.jar" Main
```
> On Mac/Linux use `:` instead of `;` in classpath: `-cp ".:path/to/connector.jar"`

#### Option B: Using IntelliJ IDEA (Recommended)
1. Open IntelliJ → File → Open → select `LibraryManagementSystem/`
2. Right-click `src/` → Mark Directory As → Sources Root
3. File → Project Structure → Libraries → Click `+` → Add the MySQL JAR
4. Open `src/Main.java` → Click the green ▶ Run button

#### Option C: Using Eclipse
1. File → New → Java Project → Name it `LibraryManagementSystem`
2. Drag all files into `src/`
3. Right-click project → Build Path → Add External Archives → select MySQL JAR
4. Run `Main.java`

---

## 🔑 Default Login Credentials

| Role       | Email                | Password   |
|------------|----------------------|------------|
| Librarian  | alice@library.com    | admin123   |
| Member     | bob@library.com      | member123  |

> **Note:** Librarians have full CRUD access. Members can only view and search books.

---

## 📋 Menu Options

```
  1. Add Book        ← Librarian only
  2. View All Books  ← Everyone
  3. Update Book     ← Librarian only
  4. Delete Book     ← Librarian only
  5. Search Book     ← Everyone (by title OR author)
  6. View by Genre   ← Everyone (uses HashMap grouping)
  7. Logout / Exit
```

---

## 🗃️ Database Tables

### books
| Column         | Type         | Notes                    |
|----------------|--------------|--------------------------|
| book_id        | INT (PK, AI) | Auto-incremented          |
| title          | VARCHAR(200) | Required                 |
| author         | VARCHAR(150) | Required                 |
| genre          | VARCHAR(100) | Optional                 |
| year_published | INT          | e.g., 1984               |
| is_available   | BOOLEAN      | TRUE = available          |

### users
| Column   | Type              | Notes               |
|----------|-------------------|---------------------|
| user_id  | INT (PK, AI)      | Auto-incremented     |
| name     | VARCHAR(100)      | Full name            |
| email    | VARCHAR(150)      | Unique, used for login|
| password | VARCHAR(100)      | Plain text (demo)    |
| role     | ENUM              | MEMBER or LIBRARIAN  |
