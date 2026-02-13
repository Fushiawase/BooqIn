package fr.uge.booqin.application;

import fr.uge.booqin.component.Author;
import fr.uge.booqin.component.Book;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;


public final class BooksUpdater {
    private static final Logger logger = Logger.getLogger(BooksUpdater.class.getName());
    private final static int AUTHORS_BOOKS_ADDED_BY_UPDATES = 5;
    private final BookApiAdapter bookApi;
    private final List<Author> remainingAuthors;

    public BooksUpdater(BookApiAdapter bookApi, List<Author> authors) {
        this.bookApi = bookApi;
        this.remainingAuthors = new ArrayList<>(authors);
    }

    private List<Author> nextAuthorsToAdd() {
        var nextAuthors = new ArrayList<Author>();
        for (var i = 0; i < AUTHORS_BOOKS_ADDED_BY_UPDATES; i++) {
            nextAuthors.add(remainingAuthors.remove(ThreadLocalRandom.current().nextInt(remainingAuthors.size())));
        }
        return nextAuthors;
    }

    public List<Book> booksToAdd() {
        var authors = nextAuthorsToAdd();

        var books = authors.stream()
                .map(author -> {
                    try {
                        return bookApi.getBooksFromAuthor(author);
                    } catch (IOException | InterruptedException e) {
                        logger.severe("Error with google API");
                        return new ArrayList<Book>();
                    }
                })
                .filter(list -> !list.isEmpty())
                .toList();

        return books.stream().reduce(new ArrayList<>(), (l1, l2) -> {
                l1.addAll(l2);
                return l1;
            });
    }
}
