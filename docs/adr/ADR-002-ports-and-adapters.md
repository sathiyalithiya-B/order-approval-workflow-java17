# ADR-002: Ports and adapters

- **Status:** Accepted
- **Decision:** Repository, notification, and time are interfaces owned by the application layer. In-memory implementations live in the adapter layer.
- **Reason:** Tests can replace infrastructure without changing business rules.
- **Consequence:** A future database or messaging integration can implement the same ports.
