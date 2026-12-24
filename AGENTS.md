# Ecommerce instructions

- `om` (orders, port 8082) and `pim` (products, port 8081) are separate Gradle builds. Run `./gradlew test` inside each one with JDK 11 or 17; Gradle 7.5.1 does not support newer JDKs.
- Tests use in-memory H2 through `src/test/resources/application.properties`. Never point them at an existing PostgreSQL database.
- `om` calls `pim` over HTTP. Mock that call in tests. Product ids are stored comma-separated without spaces or brackets.
- Keep `useJUnitPlatform()` in both builds. Without it Gradle skips the JUnit 5 tests and still reports success.
