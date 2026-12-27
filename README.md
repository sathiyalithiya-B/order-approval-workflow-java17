# Order Approval Workflow (Java 17)

A small multi-module Clean Architecture example based on the supplied order-domain brief.

## Business rules implemented
- States: `DRAFT`, `CONFIRMED`, `PAID`, `CANCELLED`.
- An order needs at least one line before confirmation.
- Quantity must be a positive whole number.
- A cancelled order cannot be paid.
- A paid order cannot be cancelled or moved back to draft.
- Total is calculated from immutable line prices and quantities.
- Domain code has no Spring, JPA, HTTP, or database dependency.

## Architecture
- `order-domain`: Order aggregate, order lines, states, domain events.
- `order-application`: use-case service and ports for persistence, notifications, and time.
- `order-adapters`: in-memory adapters and runnable console demonstration.
- `docs/adr`: architecture decision records.

## Requirements
- JDK 17+
- Maven 3.8+

## Run
From the project root:

```bash
mvn clean test
mvn -pl order-adapters -am package
java -cp order-adapters/target/classes:order-application/target/classes:order-domain/target/classes com.example.order.adapter.console.OrderApplication
```

On Windows, use `;` instead of `:` in the Java classpath.

## Example output
```text
Order ID : <generated UUID>
State    : PAID
Total    : Rs. 980.00
Paid     : Rs. 980.00
Events   : 2
```

## Notes
The in-memory repository is for learning and testing; data is not retained after the program exits. The project intentionally avoids framework/database dependencies in the domain. JUnit 5 is used only for tests.
