package fr.uge.booqin.converter;

import fr.uge.booqin.component.Genre;
import fr.uge.booqin.data.genre.DBGenre;

import java.util.Objects;

public final class GenreConverter {
    public static Genre convert(DBGenre genre) {
        Objects.requireNonNull(genre);
        return new Genre(genre.getName());
    }

    public static DBGenre convert(Genre genre) {
        Objects.requireNonNull(genre);
        return new DBGenre(genre.name());
    }
}
