package fr.uge.booqin.application;

import fr.uge.booqin.component.Book;
import fr.uge.booqin.component.BookInstance;
import fr.uge.booqin.converter.BookConverter;

import fr.uge.booqin.converter.BookInstanceConverter;
import fr.uge.booqin.data.author.DBAuthorService;
import fr.uge.booqin.data.book.DBBook;
import fr.uge.booqin.data.book.DBBookService;
import fr.uge.booqin.data.bookinstance.DBBookInstance;
import fr.uge.booqin.data.bookinstance.DBBookInstanceService;
import fr.uge.booqin.data.user.DBUserService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
public class BookService {
    private final DBBookService dbBookService;
    private final DBAuthorService dbAuthorService;
    private final DBBookInstanceService dbBookInstanceService;
    private final DBUserService dbUserService;

    public BookService(DBBookService dbBookService, DBAuthorService dbAuthorService, DBBookInstanceService dbBookInstanceService, DBUserService dbUserService) {
        this.dbBookService = dbBookService;
        this.dbAuthorService = dbAuthorService;
        this.dbBookInstanceService = dbBookInstanceService;
        this.dbUserService = dbUserService;
    }

    public Optional<Book> findBookByIsbn(String isbn) {
        return dbBookService.findBookByIsbn(isbn).map(BookConverter::toDTO);
    }

    public Optional<Book> insertBook(Book book) {
        Objects.requireNonNull(book);

        var dbAuthors = book.authors().stream()
                .map(dbAuthorService::insertOrGetAuthor)
                .toList();
        return dbBookService.insertBook(book.isbn(), book.name(), dbAuthors, book.releaseDate()).map(BookConverter::toDTO);
    }

    public List<Book> findBooksByName(String title) {
        return dbBookService.findBooksByName(title).stream().map(BookConverter::toDTO).toList();
    }

    public Page<Book> searchBooks(String title, String author, LocalDate dateMin, LocalDate dateMax, Pageable pageable) {
        return dbBookService.searchBooks(title, author, dateMin, dateMax, pageable)
                .map(BookConverter::toDTO);
    }

    public void deleteBook(String id) {
        dbBookService.deleteBook(id);
    }

    @Transactional
    public Set<DBBookInstance> findAllByDBBookAndStatus(String isbn, DBBookInstance.BookStatus bookStatus){
        var dbBook = dbBookService.findBookByIsbn(isbn).orElseThrow();
        return dbBookInstanceService.findAllByDBBookAndStatus(dbBook, bookStatus);
    }

    public Optional<BookInstance> addBookInstance(String isbn, String username, String condition){
        var dbUser = dbUserService.getUserByName(username);
        var dbBook = dbBookService.findBookByIsbn(isbn);
        if(dbUser.isEmpty() || dbBook.isEmpty())
            return Optional.empty();
        var dbBookInstance = new DBBookInstance(dbBook.get(), dbUser.get(), null, DBBookInstance.BookStatus.IDLE, LocalDateTime.now(), LocalDateTime.now(), condition);
        dbBookInstanceService.save(dbBookInstance);
        return Optional.of(BookInstanceConverter.convert(dbBookInstance));
    }
}
