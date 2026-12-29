# RoomSplit

Shared-expense management for roommates.

## Backend milestone
- Create a household group and its first member.
- Join a group using an invite code.
- Record expenses paid by a group member.
- Split costs equally or by custom shares.
- View expenses and calculate each member's net balance.

## Stack
Java 17, Spring Boot, Spring Web, Spring Data JPA, Hibernate, MySQL, Maven.

## Run locally
1. Create a MySQL database: `CREATE DATABASE roomsplit;`
2. Update database credentials in `src/main/resources/application.properties`.
3. Run: `mvn spring-boot:run`
4. API base URL: `http://localhost:8080`

## API
| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/groups` | Create a group |
| POST | `/api/groups/join` | Join using invite code |
| POST | `/api/groups/{groupId}/expenses` | Add an expense |
| GET | `/api/groups/{groupId}/expenses` | List expenses |
| GET | `/api/groups/{groupId}/balances` | View balances |

## Split rules
- EQUAL: divides the total into cents and distributes leftover cents one by one, ensuring the shares equal the expense.
- CUSTOM: validates that all submitted shares add up exactly to the expense total.

A positive net balance means the member should receive money; a negative balance means the member owes money.

This is an educational backend milestone, not a production-ready application. Authentication, authorization, settlement recording, database migrations, and the React frontend are future milestones.
