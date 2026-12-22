# 🎵 Recording Studio Console Application

A Java console application for managing a recording studio catalog of **artists, albums, songs, users, and playlists**. It uses MySQL through JDBC and follows a presentation/service/repository architecture.

Created as a final project for the **Programming (Java) NC III** course.

---

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Database Design](#database-design)
- [Use Cases](#use-cases)
- [Getting Started](#getting-started)
- [Running the App](#running-the-app)
- [Sample Usage](#sample-usage)
- [Design Decisions](#design-decisions)
- [Troubleshooting](#troubleshooting)
- [Author](#author)

---

## Features

- Login and account registration
- BCrypt password hashing
- Role-based dashboards:
  - `USER`: browse artists, albums, and songs, and search the song catalog
  - `ADMIN`: access management menus for songs, artists, albums, playlists, and users
- CRUD operations for the five main entities
- Search for artists, albums, songs, users, and playlists
- Archive and restore for artists, albums, songs, users, and playlists
- Permanent delete for catalog and account records
- One playlist per user enforced by a unique `playlists.user_id` constraint
- Enter-to-keep-current-value behavior in several update screens
- Table-style console output
- ANSI screen-clearing support in the console
- SQL parameterization with `PreparedStatement`

> The database includes a `playlist_songs` many-to-many table, but the current console application does not expose add/remove-song playlist operations.

---

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Database | MySQL |
| Database access | JDBC and `PreparedStatement` |
| Build tool | Apache Maven |
| Password hashing | jBCrypt 0.4 |
| MySQL driver | MySQL Connector/J 9.7.0 |
| User interface | Java console / `Scanner` |

---

## Architecture

The application follows a three-tier architecture:

```text
┌────────────────────┐
│  Presentation Tier │  cliview classes; menus and console input/output
└─────────┬──────────┘
          │ calls
┌─────────▼──────────┐
│    Service Tier    │  validation and application rules
└─────────┬──────────┘
          │ calls
┌─────────▼──────────┐
│  Repository Tier   │  JDBC and SQL operations
└─────────┬──────────┘
          │
       ┌──▼──┐
       │MySQL│
       └─────┘
```

| Tier | Responsibility |
|---|---|
| Presentation (`cliview`) | Display menus, read input, and show operation results |
| Service | Validate requests and coordinate repository calls |
| Repository | Execute SQL and map database rows to model objects |

Plain Java model objects are shared across tiers, and each repository/service pair is accessed through interfaces.

**Main principles used:** separation of concerns, constructor injection, programming to interfaces, and use of `try-with-resources`.

---

## Project Structure

```text
RecordingStudioApplication
├── pom.xml
├── README.md
├── database
│   └── studio_db.sql
└── src
    └── main
        ├── java
        │   └── com/joysistvi/recordingapp
        │       ├── App.java
        │       ├── cliview
        │       │   ├── AlbumView.java
        │       │   ├── ArtistView.java
        │       │   ├── PlaylistView.java
        │       │   ├── SongView.java
        │       │   └── UserView.java
        │       ├── config
        │       │   └── DbConnection.java
        │       ├── model
        │       │   ├── Album.java
        │       │   ├── Artist.java
        │       │   ├── Playlist.java
        │       │   ├── Song.java
        │       │   └── User.java
        │       ├── repository
        │       │   ├── *Repository.java
        │       │   └── *RepositoryImpl.java
        │       ├── service
        │       │   ├── *Service.java
        │       │   └── *ServiceImpl.java
        │       └── view
        │           └── Duplicate view package classes
        └── test
```

`App.java` imports and wires the classes from the `cliview` package.

---

## Database Design

**Database name:** `studio_db`

The SQL script is in `database/studio_db.sql`. It creates the database, tables, foreign keys, and unique constraints.

### Entity Relationships

- An Artist creates many Albums.
- An Album contains many Songs.
- A User has at most one Playlist (`playlists.user_id` is unique).
- A Playlist can contain many Songs through `playlist_songs`.
- Each entity has an `is_archived` column to support archive and restore operations.

```mermaid
erDiagram
    ARTISTS ||--o{ ALBUMS : creates
    ALBUMS ||--o{ SONGS : contains
    USERS ||--o| PLAYLISTS : has
    PLAYLISTS ||--o{ PLAYLIST_SONGS : contains
    SONGS ||--o{ PLAYLIST_SONGS : appears_in

    ARTISTS {
        int id PK
        varchar name
        boolean is_archived
    }
    ALBUMS {
        int id PK
        varchar name
        int year
        int artist_id FK
        boolean is_archived
    }
    SONGS {
        int id PK
        varchar title
        varchar genre
        varchar length
        int album_id FK
        boolean is_archived
    }
    USERS {
        int id PK
        varchar username
        varchar password
        varchar email
        varchar role
        boolean is_archived
    }
    PLAYLISTS {
        int id PK
        varchar name
        int user_id FK
        boolean is_archived
    }
    PLAYLIST_SONGS {
        int playlist_id PK
        int song_id PK
    }
```

### Tables

| Table | Important columns |
|---|---|
| `artists` | `id`, `name`, `is_archived` |
| `albums` | `id`, `name`, `year`, `artist_id`, `is_archived` |
| `songs` | `id`, `title`, `genre`, `length`, `album_id`, `is_archived` |
| `users` | `id`, `username`, `password`, `email`, `role`, `is_archived` |
| `playlists` | `id`, `name`, `user_id` (unique), `is_archived` |
| `playlist_songs` | `playlist_id`, `song_id` (composite primary key) |

The SQL script does not insert sample records. Register a user through the application, then promote it to an administrator manually if needed:

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';
```

---

## Use Cases

**All logged-in users:**
- Login
- Access the role-specific dashboard

**User:**
- Register an account
- Browse active artists
- Browse active albums
- Browse active songs
- Search songs

**Admin:**
- View, create, update, search, archive, restore, and permanently delete artists
- View, create, update, search, archive, restore, and permanently delete albums
- View, create, update, search, archive, restore, and permanently delete songs
- View, create, update, search, archive, restore, and permanently delete playlists
- View, create, update, search, archive, restore, and permanently delete users

Self-registration creates a `USER` account. A database administrator or direct SQL update must assign the `ADMIN` role.

---

## Getting Started

### Prerequisites

- JDK 21 or newer
- MySQL 8.x or a compatible MySQL server
- Apache Maven 3.8+
- IntelliJ IDEA or VS Code with Java extensions (recommended)
- Git

### 1. Clone the repository

```bash
git clone https://github.com/franzclarencesy-arch/b526-csp1-sy-franzclarence.git
cd b526-csp1-sy-franzclarence
```

### 2. Create the database

From MySQL Workbench or the MySQL CLI:

```bash
mysql -u root -p < database/studio_db.sql
```

You can also open `database/studio_db.sql` in MySQL Workbench and execute the script.

### 3. Configure the database connection

Open:

```text
src/main/java/com/joysistvi/recordingapp/config/DbConnection.java
```

Update the URL and credentials if your local MySQL setup differs:

```java
private final static String URL = "jdbc:mysql://localhost:3306/studio_db";
private final static String USERNAME = "root";
private final static String PASSWORD = "";
```

Never commit real database passwords.

### 4. Create an admin account

1. Run the application.
2. Register an account.
3. In MySQL, promote that account:

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';
```

Log out and log in again to access the admin dashboard.

---

## Running the App

### From IntelliJ IDEA

1. Open the project folder.
2. Let Maven import the dependencies.
3. Open `src/main/java/com/joysistvi/recordingapp/App.java`.
4. Run the `main()` method.

### From VS Code

1. Open the project folder.
2. Install Java and Maven support if prompted.
3. Open `App.java` and select **Run Java**.

### From the terminal

Build and compile the project:

```bash
mvn clean compile
```

Generate the dependency classpath, then run the app on Windows PowerShell:

```powershell
mvn dependency:build-classpath -Dmdep.outputFile=target/classpath.txt -Dmdep.includeScope=runtime
$classpath = Get-Content target/classpath.txt -Raw
java -cp "target/classes;$classpath" com.joysistvi.recordingapp.App
```

The current Maven configuration does not define a runnable shaded JAR, so `mvn exec:java` or `java -jar` may not find the MySQL and BCrypt dependencies automatically.

---

## Sample Usage

```text
=== RECORDING STUDIO APP ===
1. Login
2. Register Account
3. Exit
Choose an option: 1

Enter username: admin
Enter password:

=== ADMIN DASHBOARD ===
1. Song Management
2. Artist Management
3. Album Management
4. Playlist Management
5. Users Management
0. Back

=== SONG MANAGEMENT ===
1. View All Active Songs
2. Create Song
3. Update Song
4. Search Songs
5. Archive Song
6. Restore Song
7. Delete Song
0. Back
```

The console redisplays lists after many operations and asks for IDs to update, archive, restore, or delete records.

---

## Design Decisions

- **Java 21 is used** because it is the compiler and target version configured in `pom.xml`.
- **Soft delete is implemented with `is_archived`** for all entities instead of immediately removing records.
- **Permanent delete is also available** for each entity management menu.
- **BCrypt hashes passwords** instead of storing plain-text passwords.
- **Role is stored as a `VARCHAR`** with `ADMIN` or `USER` values for beginner-friendly implementation.
- **Repositories use `PreparedStatement`** to reduce SQL injection risk and improve parameter handling.
- **Interfaces separate service and repository contracts** from their implementations.
- **The presentation classes print messages** while services focus on validation and repository coordination.
- **Song length is stored as text** so values such as `3:45` remain easy to read and enter.
- **A unique `user_id` constraint** represents the one-to-one relationship between users and playlists.

---

## Troubleshooting

| Problem | Fix |
|---|---|
| `No suitable driver found` | Make sure MySQL Connector/J is on the runtime classpath or run through your Java IDE |
| `Access denied for user 'root'` | Check `USERNAME` and `PASSWORD` in `DbConnection.java` |
| `Unknown database 'studio_db'` | Import and execute `database/studio_db.sql` |
| `Communications link failure` | Start MySQL and verify that it runs on port `3306` |
| Maven does not recognize the project | Run `mvn clean compile` from the project root |
| Console output does not clear in IDE | ANSI clearing may require an IDE terminal that supports it |
| Duplicate user or email | Registration rejects an existing username and relies on the database unique constraints for duplicate emails |
| Cannot enter the admin dashboard | Update the account role to `ADMIN` in MySQL, log out, and log in again |

---

## Author

**Franz Clarence E. Sy**  
GitHub: [@franzclarencesy-arch](https://github.com/franzclarencesy-arch)

Student, Programming (Java) NC III, Joysis Tech Voc Inc.

---

## Acknowledgements

- Course instructor: Jareth Ronquillo, Joysis Tech Voc Inc.
