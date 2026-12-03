import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

public class BookEqualityDemo {
    private static final class Book {
        private final String isbn;
        private final String title;

        Book(String isbn, String title) {
            this.isbn = Objects.requireNonNull(isbn);
            this.title = Objects.requireNonNull(title);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Book)) return false;
            Book book = (Book) other;
            return isbn.equals(book.isbn);
        }

        @Override
        public int hashCode() {
            return isbn.hashCode();
        }

        @Override
        public String toString() {
            return isbn + ": " + title;
        }
    }

    public static void main(String[] args) {
        Book first = new Book("978-1", "Java Basics");
        Book sameIsbn = new Book("978-1", "Java Basics, revised title");
        List<Book> books = new ArrayList<>(List.of(first, new Book("978-2", "Collections"), sameIsbn));
        Book query = new Book("978-1", "Search key");

        System.out.println("Same reference: " + (first == query));
        System.out.println("Equal ISBN: " + first.equals(query));
        System.out.println("Contains: " + books.contains(query));
        System.out.println("First: " + books.indexOf(query));
        System.out.println("Last: " + books.lastIndexOf(query));
        System.out.println("Frequency: " + Collections.frequency(books, query));
        System.out.println("Unique ISBNs: " + new HashSet<>(books).size());
    }
}
