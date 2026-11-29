# Changelog

## Unreleased — November 2026

- Eight HTTP client contract tests using a local JDK HTTP server: CRUD requests, authorization forwarding, 401/404/422 responses and JSON schema rejection.
- Reusable JSON schema for user responses, also applied to live integration scenarios.
- Inject a request specification into the API client to select an isolated test environment.
- Configure API URL and authorization through JVM properties, environment variables or the existing properties file.
- Validate user creation before running CRUD assertions; run cleanup after failures.
- Explicit Java 21 build configuration, CI contract test execution and downloadable test results.

Local contracts validate this client's HTTP behavior with stub responses. They do not certify an external API or its authentication rules.
