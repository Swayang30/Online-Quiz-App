# Online Quiz Application

This is a complete, runnable JavaFX project for an online quiz application built with Gradle.

## Features

- User authentication (Sign Up / Login) with hashed passwords.
- Administrator and User roles.
- Admins can create, edit, and delete quizzes.
- Quizzes contain multiple-choice questions.
- Users can take quizzes and receive immediate feedback.
- Final scores are recorded after each attempt.
- Users can view their past quiz results.
- A leaderboard displays users ranked by their average score.

## How to Run

### 1. Prerequisites
- **Java JDK 21** or later.
- **Gradle 8.4** or later.
- **MySQL Server 8.0** or later.

### 2. Database Setup
1.  Open your MySQL command line client or a GUI tool like MySQL Workbench.
2.  Run the `schema.sql` script located in the root of the project directory. This will (the application now attempts to auto-initialize the database, but running the script manually is still an option):
    - Create the `quiz_app` database.
    - Create all the necessary tables (`users`, `quizzes`, `questions`, etc.).
    - Insert a default **admin** user with the username `admin` and password `adminpass`.

### 3. Configure Database Connection
1.  Navigate to `src/main/java/com/example/onlinequizapp/util/DatabaseConnection.java`.
2.  Update the `USER` and `PASSWORD` constants with your own MySQL username and password.

    ```java
    private static final String USER = "your_mysql_username";
    private static final String PASSWORD = "your_mysql_password";
    ```

### 4. Build and Run the Application
1.  Open a terminal or command prompt in the `OnlineQuizApp` root directory.
2.  Execute the Gradle `run` task.

    On Windows:
    ```bash
    .\gradlew.bat run
    ```
    On macOS/Linux:
    ```bash
    ./gradlew run
    ```
3.  The application will build and the login window will appear. You can log in as the default admin or create a new user account.

## Project Structure
- `src/main/java`: Contains all the Java source code.
  - `com/example/onlinequizapp`: The main package.
    - `controller`: JavaFX controllers (the "C" in MVC).
    - `dao`: Data Access Objects for database operations.
    - `model`: Model classes (the "M" in MVC).
    - `service`: Application services (e.g., managing current user state).
    - `util`: Utility classes like the database connector.
    - `Main.java`: The main application entry point.
- `src/main/resources`: Contains non-code resources.
  - `com/example/onlinequizapp/view`: FXML files for the UI (the "V" in MVC).
- `build.gradle.kts`: The Gradle build script with all dependencies.
- `schema.sql`: The database creation script.
Note: Starting with this version, the application will attempt to initialize the database at startup by executing `schema.sql` from the resources path if the `quiz_app` database does not exist or is not accessible. Make sure your MySQL server is running and that the credentials in `DatabaseConnection.java` (USER and PASSWORD) are correct. If you prefer to setup the database manually, run `schema.sql` with your preferred MySQL client.
- `README.md`: This file.
