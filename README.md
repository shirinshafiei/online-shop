# Online Shop

A console online shop written in Java (Maven, in-memory storage, no database). Course project for Software Design Principles, Amirkabir University of Technology. Phase 2 refactors the Phase 1 code to follow the SOLID principles and documents it with UML diagrams.

## Group
| Member | Student number | Branch |
|---|---|---|
| Shirin Shafiei | 40313019 | `member-1` |
| Zhina Dadashian | 40313013 | `member-2` |

## What it does
Registration and login, profile and addresses, product browsing (search, filter, sort), shopping cart, checkout and payment (simulated gateway), stock management, reviews and an admin panel

## Run
Needs JDK 17+ and Maven.

```
mvn test
mvn package
java -jar target/online-shop-1.0-SNAPSHOT.jar
```

Or open the folder in IntelliJ IDEA and run `org.example.Main`.

Demo accounts:

| Role | Login | Password |
|---|---|---|
| Admin | admin@shop.com | Admin@123 |
| Customer | customer@shop.com | Customer@123 |

About 25% of simulated payments fail on purpose, so retrying a payment can be tried.

## Structure
```
src/main/java/org/example
  Main, DataSeeder      entry point and demo data
  cli/                  menus, screens, console input/output
  service/              use cases (rules of the shop)
  service/port/         interfaces owned by the service layer (repositories, hasher, gateway ...)
  service/adapter/      implementations of the ports (in-memory repositories, PBKDF2, simulated gateway)
  model/                entities, value object, enums (depends on nothing)
src/test/java           unit and contract tests
docs/                   UML diagrams (.drawio), SOLID report, design document
```
Dependency direction: `Main -> cli -> service -> model`. Use cases depend only on ports; only `Main` knows the adapters.

## Documents
- `docs/`: class, object, activity, component and deployment diagrams
- `docs/`: sequence diagram (bonus)
- `docs/design_doc`: what was changed for each SOLID principle and why

## Git workflow
`main` (stable) <- `develop` <- `member-1`, `member-2` <- `feature/*`. Features are merged into the personal branch by pull request, then the personal branch into `develop` after a review by the other member. Commit messages follow `<type>: <short summary>`.
