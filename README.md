# Books REST API

A Spring Boot REST API for managing a collection of books with full CRUD operations, pagination, and advanced filtering/sorting.

## Technology Stack

- **Spring Boot 3.4.2**
- **Java 21**
- **Maven**
- **In-memory storage (ArrayList)**

## How to Run

```bash
mvn spring-boot:run
```

The server starts at `http://localhost:8080`.

---

## API Endpoints

### 1. GET /api/books - Get All Books

Returns the full list of books.

```
GET http://localhost:8080/api/books
```

![GET all books](screenshots/Screenshot%2011.png)

---

### 2. GET /api/books/{id} - Get Book by ID

Returns a single book by its ID.

```
GET http://localhost:8080/api/books/3
```

![GET book by ID](screenshots/Screenshot%201.png)

---

### 3. POST /api/books - Create a New Book

Creates a new book. Send a JSON body with title, author, and price.

```
POST http://localhost:8080/api/books
Content-Type: application/json

{
    "id": 16,
    "title": "React.js in Action",
    "author": "Joshua Lopez",
    "price": 44.99
}
```

![POST create book](screenshots/Screenshot%203.png)

---

### 4. PUT /api/books/{id} - Update a Book (Full Update)

Replaces all fields of an existing book. Send a complete JSON body.

```
PUT http://localhost:8080/api/books/1
Content-Type: application/json

{
    "title": "Spring Boot in Action (PUT)",
    "author": "Craig Walls",
    "price": 490.99
}
```

![PUT update book](screenshots/Screenshot%204.png)

---

### 5. PATCH /api/books/{id} - Partial Update a Book

Updates only the fields you provide. Other fields remain unchanged.

```
PATCH http://localhost:8080/api/books/2
Content-Type: application/json

{
    "price": 550.00
}
```

![PATCH partial update](screenshots/Screenshot%205.png)

---

### 6. DELETE /api/books/{id} - Delete a Book

Removes a book by its ID. Returns the remaining list of books.

```
DELETE http://localhost:8080/api/books/15
```

![DELETE book](screenshots/Screenshot%2012.png)

---

### 7. GET /api/books/search - Search by Title

Searches books by title (case-insensitive, partial match).

```
GET http://localhost:8080/api/books/search?title=spring
```

![Search by title](screenshots/Screenshot%206.png)

---

### 8. GET /api/books/price-range - Filter by Price Range

Filters books within a price range. Both parameters are optional.

```
GET http://localhost:8080/api/books/price-range?minPrice=30&maxPrice=40
```

![Price range](screenshots/Screenshot%207.png)

---

### 9. GET /api/books/sorted - Sort Books

Sorts books by a field in ascending or descending order.

| Parameter | Values | Default |
|-----------|--------|---------|
| sortBy | `title`, `author` | `title` |
| order | `asc`, `desc` | `asc` |

```
GET http://localhost:8080/api/books/sorted?sortBy=author&order=desc
```

![Sorted books](screenshots/Screenshot%208.png)

---

### 10. GET /api/books/paginated - Pagination

Returns a paginated response with metadata.

| Parameter | Description | Default |
|-----------|-------------|---------|
| page | Page number (0-based) | `0` |
| size | Number of books per page | `5` |

```
GET http://localhost:8080/api/books/paginated?page=0&size=3
```

Response includes:
```json
{
    "content": [ ... ],
    "currentPage": 0,
    "pageSize": 3,
    "totalBooks": 16,
    "totalPages": 6
}
```

![Paginated books](screenshots/Screenshot%209.png)

---

### 11. GET /api/books/advanced - Advanced Filtering + Sorting + Pagination

Combines filtering, sorting, and pagination in a single endpoint. All parameters are optional.

| Parameter | Description | Default |
|-----------|-------------|---------|
| title | Filter by title (partial, case-insensitive) | _(none)_ |
| author | Filter by author (partial, case-insensitive) | _(none)_ |
| minPrice | Minimum price filter | _(none)_ |
| maxPrice | Maximum price filter | _(none)_ |
| sortBy | Sort field: `title`, `author`, `price` | `title` |
| order | Sort direction: `asc`, `desc` | `asc` |
| page | Page number (0-based) | `0` |
| size | Items per page | `5` |

```
GET http://localhost:8080/api/books/advanced?author=martin&minPrice=30&sortBy=price&order=desc&page=0&size=5
```

![Advanced endpoint](screenshots/Screenshot%2010.png)
