package fr.uge.booqin.converter;

import fr.uge.booqin.component.Author;
import fr.uge.booqin.data.author.DBAuthor;

import java.util.Objects;

public class AuthorConverter {
    public static Author convert(DBAuthor dbAuthor) {
        return new Author(dbAuthor.getFullName());
    }

    public static DBAuthor convert(Author author) {
        Objects.requireNonNull(author);
        return new DBAuthor(author.fullname());
    }
}
