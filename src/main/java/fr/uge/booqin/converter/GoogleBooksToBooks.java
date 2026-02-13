package fr.uge.booqin.converter;

import fr.uge.booqin.component.Author;
import fr.uge.booqin.component.Book;
import fr.uge.booqin.component.googlebookapiutils.GoogleBook;
import fr.uge.booqin.component.googlebookapiutils.GoogleBooks;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.List;
import java.util.Objects;

public final class GoogleBooksToBooks {
    private static final DateTimeFormatter formatter = new DateTimeFormatterBuilder()
            .appendOptional(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX"))
            .appendOptional(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))
            .appendOptional(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            .appendOptional(DateTimeFormatter.ofPattern("yyyy-MM"))
            .appendOptional(DateTimeFormatter.ofPattern("yyyy"))
            .parseDefaulting(ChronoField.DAY_OF_MONTH, 1)
            .parseDefaulting(ChronoField.MONTH_OF_YEAR, 1)
            .toFormatter();



    public static List<Book> convert(GoogleBooks googleBooks)  {
        return googleBooks.items().stream()
                .map(GoogleBooksToBooks::toBook)
                .filter(Objects::nonNull)
                .toList();
    }

    private static Book toBook(GoogleBook googleBook) {
        var bookInfo = googleBook.volumeInfo();

        if (bookInfo.hasImportantNullField()) {
            return null;
        }

        return new Book(bookInfo.industryIdentifiers().getFirst().identifier(),
                bookInfo.title(),
                bookInfo.authors().stream().map(Author::new).toList(),
                LocalDate.parse(bookInfo.publishedDate(), formatter),
                null,
                null //TODO : Rajouter plus d'info aux livres
        );
    }
}
/*
INSERT INTO DBADDRESS ( ID , CITY_NAME , STREET_NAME , STREET_NUMBER, POST_CODE  ) VALUES (1, 'a', 'a', 1, 1);
 INSERT INTO DBUSER  (
USER_NAME ,
FIRST_NAME ,
LAST_NAME ,
ADDRESS_ID ,
 EMAIL ,
PASSWORD)
VALUES ('user', 'a', 'b', 1, 'toto@gmail.com', '$2a$12$1d9vykDBqGPdPEblAKw8N.kQpthSddyvjkZjG3NlXRjLD3Z6Tr/2.');
*/