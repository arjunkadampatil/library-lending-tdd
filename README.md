# Library Lending (built test-first)

A small library lending app: a Spring Boot REST API and a React front end.

Every feature was written test-first. Each `test:` commit adds a failing test, the
`feat:` commit after it makes that test pass, and `refactor:` commits change the
structure with all tests green. Read the story with:

    git log --oneline --reverse

## API

| Method | Path | Result |
| --- | --- | --- |
| GET | `/api/books` | List all books |
| POST | `/api/books` | Add a book (`title` and `author` required, else 400) |
| POST | `/api/books/{id}/borrow` | Borrow a book; 409 if it is already out |
| POST | `/api/books/{id}/return` | Return a book; 409 if it is not out |

An unknown id returns 404 with `{"error": "Book 7 not found"}`.

## Design

- `Book` holds the lending rules and is unit-tested without Spring (`BookTest`).
- `LibraryService` loads books and applies those rules inside a transaction.
- `BookController` maps HTTP to the service; `ApiExceptionHandler` turns rule
  violations into 404/409 responses with an `error` message.
- The React app (`frontend/src/App.jsx`) lists, adds, borrows and returns books and
  shows the API's error message.

## Run it

    cd backend && mvn spring-boot:run           # API on http://localhost:8080
    cd frontend && npm install && npm run dev   # UI on http://localhost:5173

## Tests

    cd backend && mvn test     # JUnit 5, MockMvc, H2
    cd frontend && npm test    # Vitest, React Testing Library

Both suites run on every push in GitHub Actions.

## Stack

Java 17, Spring Boot 3.3, Spring Data JPA, H2, React 18, Vite, Vitest, GitHub Actions.
