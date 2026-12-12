# HelpDesk — IT Support Ticket Management

A beginner-friendly Java web application for logging and managing everyday IT support incidents. HelpDesk adapts a task-management REST API into an incident-tracking workflow with a browser dashboard, ticket ownership, priorities, due dates and resolution tracking.

## What it does

- Create, view, edit and delete support tickets.
- Record the reporter and assigned support engineer.
- Group issues by category, such as Network, Hardware or Software.
- Track four priorities and four ticket statuses.
- Identify overdue open or in-progress tickets and record resolution times.
- Search and filter the dashboard; view live status totals.
- Keep tickets across restarts using a local H2 database.

## Technology stack

Java 17 · Spring Boot 3.2.0 · Spring Web · Spring Data JPA · Hibernate · H2 · PostgreSQL (optional) · Maven · HTML5 · CSS3 · JavaScript · JUnit / MockMvc.

## Run on Windows (or Linux/macOS)

Install JDK 17 or a compatible JDK 21 and Apache Maven 3.6.3 or newer. Open a terminal in the project folder (the folder containing `pom.xml`).

```shell
java -version
mvn -version
mvn clean test
mvn spring-boot:run
```

Open **http://localhost:8080/** in your browser. Add a category such as Network, then create your first ticket. Enter a reporter, choose a priority and optionally assign it to a support engineer. Edit the ticket to change its status to RESOLVED.

The default database is created in `data/` automatically. No database server, Node.js or API keys are required. Maven needs internet access on the first build to retrieve dependencies. Press Ctrl+C in the terminal to stop the application.

## How the code works

```text
Browser dashboard (HTML / CSS / JavaScript)
                 ↓ HTTP / JSON
REST controllers (TicketController / CategoryController)
                 ↓
Service layer (ticket rules and category checks)
                 ↓
Spring Data JPA repositories
                 ↓
H2 database (local persistent file)
```

`src/main/java/com/helpdesk/model` contains the database entities and enums. `controller` handles web requests; `service` holds business logic; `repository` defines database queries. `src/main/resources/static` contains the dashboard. `src/test/java` contains API integration tests.

## REST API

| Method | Route | Purpose |
|---|---|---|
| GET | `/api/health` | Database health and counts |
| GET / POST | `/api/tickets` | List / create tickets |
| GET / PUT / DELETE | `/api/tickets/{id}` | Read / edit / delete ticket |
| PATCH | `/api/tickets/{id}/status` | Change status (JSON string, e.g. `"RESOLVED"`) |
| GET | `/api/tickets/status/{status}` | Filter by status |
| GET | `/api/tickets/priority/{priority}` | Filter by priority |
| GET | `/api/tickets/category/{id}` | Filter by category |
| GET | `/api/tickets/overdue` | List overdue active tickets |
| GET | `/api/tickets/stats` | Counts by status |
| GET / POST | `/api/categories` | List / create categories |
| GET / PUT / DELETE | `/api/categories/{id}` | Read / update / delete category |

Example JSON for `POST /api/tickets` (Postman or another REST client):

```json
{
  "title": "VPN connection failure",
  "description": "Cannot connect to the office network.",
  "reporter": "Demo employee",
  "assignee": "Support engineer",
  "priority": "HIGH",
  "status": "OPEN"
}
```

Priorities: `LOW`, `MEDIUM`, `HIGH`, `URGENT`. Statuses: `OPEN`, `IN_PROGRESS`, `RESOLVED`, `CANCELLED`. Optional `dueDate` uses local ISO date/time (`YYYY-MM-DDTHH:mm:ss`). Optional category reference uses `{"id": 1}` after that category exists. For updates send the complete ticket form, with a category object containing a null ID to clear its category.

## Testing

Run `mvn clean test`. The included MockMvc tests cover health, required reporter validation, invalid status, creation, overdue detection, resolution and deletion. Test database is in memory and separate from local data. For manual verification, create an overdue ticket, resolve it and check that the overdue count decreases; restart and confirm saved tickets remain.

Build status of this distributed revision: JavaScript syntax, POM XML and source consistency checked; Java compilation and integration tests have not been run because the preparation environment had no Maven and no access to Maven Central. Run the above commands locally before publishing or citing it as tested.

## Optional PostgreSQL

Create a database named `helpdesk`. Set `DB_USERNAME` and `DB_PASSWORD` in your terminal environment (and `DB_URL` if the database is not on localhost). Then run `mvn spring-boot:run -Dspring-boot.run.profiles=postgres`. No PostgreSQL credentials are committed. This profile has not been tested here.

## Scope and future improvements

This is a local portfolio prototype, not a production deployment. It listens only on loopback by default and does not include authentication, role-based authorization, HTTPS, formal migrations or production security hardening. Before any public deployment, add these controls, update dependencies to supported patched releases, and test thoroughly.

