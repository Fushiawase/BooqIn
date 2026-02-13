package fr.uge.booqin.data.book;

import fr.uge.booqin.data.author.DBAuthor;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class DBBookServiceWithFailure {
    private final DBBookRepository dbBookRepository;

    public DBBookServiceWithFailure(DBBookRepository dbBookRepository) {
        this.dbBookRepository = dbBookRepository;
    }

    @Transactional
    public DBBook insertBook(String isbn, String name, List<DBAuthor> authors, LocalDate releaseDate) {
        var book = new DBBook(isbn, name, authors, releaseDate);
        dbBookRepository.save(book);
        return book;
    }

    public long totalCount() {
        return dbBookRepository.count();
    }

    public void deleteBook(String id) {
        dbBookRepository.deleteById(id);
    }

    public Optional<DBBook> findBookByIsbn(String isbn) {
        return dbBookRepository.findBookByIsbn(isbn);
    }

    public List<DBBook> findByNameContainingIgnoreCase(String title) {
        return dbBookRepository.findByNameContainingIgnoreCase(title);
    }
    public Page<DBBook> searchBooks(String title, String author, LocalDate dateMin, LocalDate dateMax, Pageable pageable) {
        return dbBookRepository.searchBooks(title, author, dateMin, dateMax, pageable);
    }

    public DBBook addBook(DBBook dbBook) {
        return dbBookRepository.save(Objects.requireNonNull(dbBook));
    }
}
