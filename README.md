# REST Assured Automation Core

Java API test automation project with REST Assured and TestNG. The suite exercises user creation, retrieval, update and deletion against an external REST API.

## Stack and structure

- Java 21, Maven, REST Assured and TestNG.
- Jackson and Lombok for the user model; JavaFaker for test data.
- `src/main/java/.../models`: request and response model.
- `src/main/java/.../utils`: test data generation.
- `src/test/java/.../base`: configuration and request specification.
- `src/test/java/.../services`: HTTP operations.
- `src/test/java/.../testcase`: assertions and test lifecycle.

## Run locally

Install JDK 21 and Maven. From the repository root:

1. Copy `src/test/resources/config.example.properties` to `src/test/resources/config.properties`.
2. Set `base.url` to your compatible test API and `api.token` to its complete Authorization header value, including the scheme when required.
3. Run:

```shell
mvn clean test
```

The API must expose `/users` with POST, GET, PUT and DELETE operations. Tests create and delete data: use an authorized test environment. `config.properties` is ignored by Git; never commit a real token.

TestNG results are written to `target/surefire-reports`. Allure and JSON schema dependencies are present, but report generation and schema assertions are not yet configured.

## Continuous integration

GitHub Actions compiles both application and test sources on pushes and pull requests to `master`. This check does **not** run the API scenarios: execution requires a configured external test environment and credentials. A successful build therefore confirms compilation only.

## Covered scenarios

- Create a fresh user before each test.
- Read a user and verify the returned email.
- Update a user and verify the returned name.
- Delete a user and verify subsequent retrieval returns 404.
- Attempt cleanup after each test.
