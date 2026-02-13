package fr.uge.booqin.application;


import fr.uge.booqin.component.Author;
import fr.uge.booqin.component.Book;

import java.io.IOException;
import java.util.List;

public sealed interface BookApiAdapter permits GoogleBookAPI {
    List<Book> getBooksFromAuthor(Author author) throws IOException, InterruptedException;
}
