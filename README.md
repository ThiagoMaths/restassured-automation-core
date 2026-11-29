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

TestNG results are written to `target/surefire-reports`. User response schemas are validated for creation, retrieval and update. Allure report generation is not yet configured.

## Continuous integration

GitHub Actions runs eight HTTP client contract tests on pushes and pull requests to `master`. A local JDK HTTP server verifies requests and supplies example responses, so no external credentials are required. These checks cover CRUD requests, authorization forwarding, 401/404/422 handling and JSON schema validation. They do not execute or certify the live API. Results are uploaded as an artifact.

## Covered scenarios

- Create a fresh user before each test.
- Read a user and verify the returned email.
- Update a user and verify the returned name.
- Delete a user and verify subsequent retrieval returns 404.
- Attempt cleanup after each test.

## November 2026 evolution

Run the isolated client contract suite without credentials:

```shell
mvn clean test -Dtest=UserApiClientContractTests
```

To execute only the live CRUD suite after configuring a test environment:

```shell
mvn clean test -Dtest=UserTests
```

Configuration precedence is JVM property (`base.url`, `api.token`), then environment variable (`API_BASE_URL`, `API_TOKEN`), then `config.properties`. Keep tokens in local configuration or your CI secret store. The token must contain the complete Authorization header value expected by the API.

The API client also accepts a `RequestSpecification` constructor argument for isolated environments. See [CHANGELOG.md](CHANGELOG.md) for the unreleased November 2026 changes.