# Wells Fargo Software Engineering Task 2

This project implements the Task 1 investment management data model using Java Persistence API (JPA) and Spring Data JPA.

## Data Model

- `Advisor` manages many `Client` records.
- `Client` owns many `Portfolio` records.
- `Portfolio` contains many `Holding` records.
- `Security` appears in many `Holding` records.
- `Holding` resolves the many-to-many relationship between `Portfolio` and `Security` and stores position-specific values such as quantity, average cost, market value, allocation percentage, and acquisition date.

## Run Tests

```bash
mvn test
```

The test suite uses an in-memory H2 database to verify that the entity mappings persist and retrieve a complete advisor/client/portfolio/holding/security graph.

