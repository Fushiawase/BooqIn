package fr.uge.booqin.application;

import fr.uge.booqin.component.Genre;
import fr.uge.booqin.converter.GenreConverter;
import fr.uge.booqin.data.genre.DBGenreService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class GenreService {
    private final DBGenreService dbGenreService;

    public GenreService(DBGenreService dbGenreService) {
        this.dbGenreService = Objects.requireNonNull(dbGenreService);
    }

    public List<Genre> getAllGenres() {
        return dbGenreService.getAllGenres().stream().map(GenreConverter::convert).toList();
    }

    public Optional<Genre> findGenreByName(String genreName) {
        return dbGenreService.findGenreByName(Objects.requireNonNull(genreName)).map(GenreConverter::convert);
    }

    public Optional<Genre> addGenre(Genre genreToAdd) {
        return dbGenreService.addGenre(GenreConverter.convert(Objects.requireNonNull(genreToAdd))).map(GenreConverter::convert);
    }

    public void removeGenre(Genre genreToRemove) {
        dbGenreService.removeGenre(GenreConverter.convert(Objects.requireNonNull(genreToRemove)));
    }
}
