# Optimistic Locking Demo

This project demonstrates how to implement and test optimistic locking in a Java application using Spring Boot, JPA, and a relational database.

## Technologies Used
- Java
- Spring Boot
- Spring Data JPA
- JUnit 5
- Docker (optional)
- Gradle

## Installation and Execution

### Prerequisites
- Java 17 or higher
- Gradle
- Docker (optional, for database)

### Local Execution
1. Clone the repository:
   ```sh
   git clone <repo-url>
   cd optimistic-locking
   ```
2. Configure the database in `src/main/resources/application.properties`.
3. Run the application:
   ```sh
   ./gradlew bootRun
   ```

### Execution with Docker
1. Start the database using Docker Compose:
   ```sh
   docker-compose up -d
   ```
2. Run the application as in the previous step.

## Project Structure
```
optimistic-locking/
├── src/
│   ├── main/java/com/lgf/locking/optimistic/
│   │   ├── controllers/         # REST Controllers
│   │   ├── model/               # JPA Entities
│   │   └── repository/          # JPA Repositories
│   └── resources/               # Configuration
│
├── test/java/com/lgf/locking/optimistic/controllers/
│   └── ProductOptimisticLockingTest.java # Optimistic locking test
├── build.gradle
├── docker-compose.yml
└── README.md
```

## Optimistic Locking
Optimistic locking is a strategy for handling concurrency in databases. It relies on a version column in the entity (e.g., `@Version` in JPA). When two transactions try to modify the same record, only the first one succeeds; the second throws an `OptimisticLockException`.

### Optimistic Locking Test
The file `ProductOptimisticLockingTest.java` contains a test that simulates two concurrent transactions on the `Product` entity. The test verifies that the second transaction throws an exception when trying to commit after the first transaction has already modified the record.

## Running Tests
To run the tests:
```sh
./gradlew test
```
Reports are generated in `build/reports/tests/test/index.html`.

## API Documentation (Swagger)
This project includes interactive API documentation using Swagger UI (Springdoc OpenAPI).

Once the application is running, you can access the Swagger UI at:
```
http://localhost:8080/swagger-ui.html
```
Or (depending on Springdoc version):
```
http://localhost:8080/swagger-ui/index.html
```

If you don't see the documentation, make sure the dependency for Springdoc OpenAPI is included in your `build.gradle`:
```groovy
implementation 'org.springdoc:springdoc-openapi-starter-webmvc-ui:2.0.4'
```

For more details, see the [Springdoc OpenAPI documentation](https://springdoc.org/).

## Credits and License
Developed by Lucas Favaro.
MIT License.
