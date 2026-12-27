# ADR-001: Keep the domain independent

- **Status:** Accepted
- **Decision:** `order-domain` uses only Java 17 classes and has no dependency on Spring, JPA, HTTP, or a database.
- **Reason:** Business rules remain testable and portable.
- **Consequence:** External integrations are implemented through application ports and adapter modules.
