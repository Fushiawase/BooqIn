package fr.uge.booqin.converter;

import fr.uge.booqin.component.Author;
import fr.uge.booqin.component.Book;
import fr.uge.booqin.data.book.DBBook;
import org.hibernate.Hibernate;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class BookConverter {
    public static Book toDTO(DBBook dbBook) {
        return new Book(
                dbBook.getIsbn(),
                dbBook.getName(),
                Hibernate.isInitialized(dbBook.getAuthors()) ? dbBook.getAuthors().stream()
                        .map(AuthorConverter::convert)
                        .collect(Collectors.toList()) : null,
                dbBook.getReleaseDate(),
                dbBook.getSynopsis(),
                dbBook.getImageUrl()
        );
    }

    public static DBBook convert(Book book) {
        Objects.requireNonNull(book);
        return new DBBook(book.isbn(), book.name(), book.authors().stream().map(AuthorConverter::convert).toList(), book.releaseDate());
    }
}
