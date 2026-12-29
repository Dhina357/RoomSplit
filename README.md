# RoomSplit

RoomSplit is a shared-expense management app for roommates. Members can create a household group, join through an invite code, record expenses, split costs equally or by custom amounts, and view net balances.

## Technology
- Backend: Java 17, Spring Boot, Spring Web, Spring Data JPA, Hibernate, MySQL, Maven
- Frontend: React 18, Vite, JavaScript, CSS

## Run the backend
1. Create a MySQL database: `CREATE DATABASE roomsplit;`
2. Set the database environment variables, or edit `src/main/resources/application.properties`:
   - `DB_URL=jdbc:mysql://localhost:3306/roomsplit`
   - `DB_USERNAME=your_mysql_username`
   - `DB_PASSWORD=your_mysql_password`
3. From the repository root, run `mvn spring-boot:run`.
4. Backend base URL: `http://localhost:8080`.

## Run the frontend
1. Open a second terminal.
2. Run `cd frontend`.
3. Run `npm install`.
4. Run `npm run dev`.
5. Open `http://localhost:5173`.

## API endpoints
| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/groups` | Create a group |
| POST | `/api/groups/join` | Join with an invite code |
| POST | `/api/groups/{groupId}/expenses` | Add an expense |
| GET | `/api/groups/{groupId}/expenses` | List group expenses |
| GET | `/api/groups/{groupId}/balances` | Calculate member balances |

## Important business rules
- Equal splits are calculated in cents. Remaining cents are distributed one at a time, so the shares always add up to the expense amount.
- Custom shares must be positive and add up exactly to the expense amount.
- A positive net balance means a member should receive money; a negative balance means the member owes money.

## Current limitations
This is a learning-stage MVP. It does not yet implement login/authentication, authorization, settlement recording, editing/deleting expenses, database migrations, or production deployment. The frontend stores the selected group in browser local storage; this is not a secure authentication mechanism.
