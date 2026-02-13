package fr.uge.booqin.data.book;

import fr.uge.booqin.data.author.DBAuthor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class DBBookService {
    private final DBBookServiceWithFailure dbBookServiceWithFailure;

    public DBBookService(DBBookServiceWithFailure dbBookServiceWithFailure) {
        this.dbBookServiceWithFailure = Objects.requireNonNull(dbBookServiceWithFailure);
    }

    public Optional<DBBook> insertBook(String isbn, String name, List<DBAuthor> authors, LocalDate releaseDate) {
        try {
            return Optional.of(dbBookServiceWithFailure.insertBook(isbn, name, authors, releaseDate));
        } catch (DataIntegrityViolationException e) {
            return Optional.empty();
        }
    }

    public long totalCount() {
        return dbBookServiceWithFailure.totalCount();
    }

    public void deleteBook(String id) {
        dbBookServiceWithFailure.deleteBook(id);
    }

    public Optional<DBBook> findBookByIsbn(String isbn) {
        return dbBookServiceWithFailure.findBookByIsbn(isbn);
    }

    public List<DBBook> findBooksByName(String title) {
        return dbBookServiceWithFailure.findByNameContainingIgnoreCase(title);
    }

    public Page<DBBook> searchBooks(String title, String author, LocalDate dateMin, LocalDate dateMax, Pageable pageable) {
        return dbBookServiceWithFailure.searchBooks(title, author, dateMin, dateMax, pageable);
    }

    public DBBook addBook(DBBook dbBook) {
        return dbBookServiceWithFailure.addBook(Objects.requireNonNull(dbBook));
    }
}
