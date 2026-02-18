package com.example.webbackend.controller;

import com.example.webbackend.entity.Book;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api")
public class BookController {

    private List<Book> books = new ArrayList<>();

    private Long nextId = 1L;

    public BookController() {
        // Add 15 books with varied data for testing
        books.add(new Book(nextId++, "Spring Boot in Action", "Craig Walls", 39.99));
        books.add(new Book(nextId++, "Effective Java", "Joshua Bloch", 45.00));
        books.add(new Book(nextId++, "Clean Code", "Robert Martin", 42.50));
        books.add(new Book(nextId++, "Java Concurrency in Practice", "Brian Goetz", 49.99));
        books.add(new Book(nextId++, "Design Patterns", "Gang of Four", 54.99));
        books.add(new Book(nextId++, "Head First Java", "Kathy Sierra", 35.00));
        books.add(new Book(nextId++, "Spring in Action", "Craig Walls", 44.99));
        books.add(new Book(nextId++, "Clean Architecture", "Robert Martin", 39.99));
        books.add(new Book(nextId++, "Refactoring", "Martin Fowler", 47.50));
        books.add(new Book(nextId++, "The Pragmatic Programmer", "Andrew Hunt", 41.99));
        books.add(new Book(nextId++, "You Don't Know JS", "Kyle Simpson", 29.99));
        books.add(new Book(nextId++, "JavaScript: The Good Parts", "Douglas Crockford", 32.50));
        books.add(new Book(nextId++, "Eloquent JavaScript", "Marijn Haverbeke", 27.99));
        books.add(new Book(nextId++, "Python Crash Course", "Eric Matthes", 38.00));
        books.add(new Book(nextId++, "Automate the Boring Stuff", "Al Sweigart", 33.50));
    }

    // get all books - /api/books
    @GetMapping("/books")
    public List<Book> getBooks() {
        return books;
    }

    // get book by id
    @GetMapping("/books/{id}")
    public Book getBook(@PathVariable Long id) {
        return books.stream().filter(book -> book.getId().equals(id))
                .findFirst().orElse(null);
    }

    // create a new book
    @PostMapping("/books")
    public List<Book> createBook(@RequestBody Book book) {
        books.add(book);
        return books;
    }

    // search by title
    @GetMapping("/books/search")
    public List<Book> searchByTitle(
            @RequestParam(required = false, defaultValue = "") String title
    ) {
        if(title.isEmpty()) {
            return books;
        }

        return books.stream()
                .filter(book -> book.getTitle().toLowerCase().contains(title.toLowerCase()))
                .collect(Collectors.toList());

    }

    // price range
    @GetMapping("/books/price-range")
    public List<Book> getBooksByPrice(
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice
    ) {
        return books.stream()
                .filter(book -> {
                    boolean min = minPrice == null || book.getPrice() >= minPrice;
                    boolean max = maxPrice == null || book.getPrice() <= maxPrice;

                    return min && max;
                }).collect(Collectors.toList());
    }

    // sort
    @GetMapping("/books/sorted")
    public List<Book> getSortedBooks(
            @RequestParam(required = false, defaultValue = "title") String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String order
    ){
        Comparator<Book> comparator;

        switch(sortBy.toLowerCase()) {
            case "author":
                comparator = Comparator.comparing(Book::getAuthor);
                break;
                case "title":
                comparator = Comparator.comparing(Book::getTitle);
            default:
                comparator = Comparator.comparing(Book::getTitle);
                break;
        }

        if("desc".equalsIgnoreCase(order)) {
            comparator = comparator.reversed();
        }

        return books.stream().sorted(comparator)
                .collect(Collectors.toList());
    }

    // update a book (full update)
    @PutMapping("/books/{id}")
    public Book updateBook(@PathVariable Long id, @RequestBody Book book) {
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId().equals(id)) {
                book.setId(id);
                books.set(i, book);
                return book;
            }
        }
        return null;
    }

    // partial update a book
    @PatchMapping("/books/{id}")
    public Book patchBook(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        Book book = books.stream().filter(b -> b.getId().equals(id))
                .findFirst().orElse(null);

        if (book == null) {
            return null;
        }

        if (updates.containsKey("title")) {
            book.setTitle((String) updates.get("title"));
        }
        if (updates.containsKey("author")) {
            book.setAuthor((String) updates.get("author"));
        }
        if (updates.containsKey("price")) {
            book.setPrice(((Number) updates.get("price")).doubleValue());
        }

        return book;
    }

    // delete a book
    @DeleteMapping("/books/{id}")
    public List<Book> deleteBook(@PathVariable Long id) {
        books.removeIf(book -> book.getId().equals(id));
        return books;
    }

    // pagination
    @GetMapping("/books/paginated")
    public Map<String, Object> getBooksPaginated(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "5") int size
    ) {
        int start = page * size;
        int end = Math.min(start + size, books.size());

        List<Book> pagedBooks;
        if (start >= books.size()) {
            pagedBooks = new ArrayList<>();
        } else {
            pagedBooks = books.subList(start, end);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("content", pagedBooks);
        response.put("currentPage", page);
        response.put("pageSize", size);
        response.put("totalBooks", books.size());
        response.put("totalPages", (int) Math.ceil((double) books.size() / size));

        return response;
    }

    // advanced: filtering + sorting + pagination combined
    @GetMapping("/books/advanced")
    public Map<String, Object> getAdvancedBooks(
            @RequestParam(required = false, defaultValue = "") String title,
            @RequestParam(required = false, defaultValue = "") String author,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false, defaultValue = "title") String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String order,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "5") int size
    ) {
        // 1. Filter
        Stream<Book> stream = books.stream();

        if (!title.isEmpty()) {
            stream = stream.filter(book -> book.getTitle().toLowerCase().contains(title.toLowerCase()));
        }
        if (!author.isEmpty()) {
            stream = stream.filter(book -> book.getAuthor().toLowerCase().contains(author.toLowerCase()));
        }
        if (minPrice != null) {
            stream = stream.filter(book -> book.getPrice() >= minPrice);
        }
        if (maxPrice != null) {
            stream = stream.filter(book -> book.getPrice() <= maxPrice);
        }

        // 2. Sort
        Comparator<Book> comparator;
        switch (sortBy.toLowerCase()) {
            case "author":
                comparator = Comparator.comparing(Book::getAuthor);
                break;
            case "price":
                comparator = Comparator.comparing(Book::getPrice);
                break;
            default:
                comparator = Comparator.comparing(Book::getTitle);
                break;
        }
        if ("desc".equalsIgnoreCase(order)) {
            comparator = comparator.reversed();
        }

        List<Book> filtered = stream.sorted(comparator).collect(Collectors.toList());

        // 3. Paginate
        int totalBooks = filtered.size();
        int start = page * size;
        int end = Math.min(start + size, totalBooks);

        List<Book> pagedBooks;
        if (start >= totalBooks) {
            pagedBooks = new ArrayList<>();
        } else {
            pagedBooks = filtered.subList(start, end);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("content", pagedBooks);
        response.put("currentPage", page);
        response.put("pageSize", size);
        response.put("totalBooks", totalBooks);
        response.put("totalPages", (int) Math.ceil((double) totalBooks / size));

        return response;
    }

}
