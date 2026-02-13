package fr.uge.booqin.data.genre;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class DBGenreService {
    private final DBGenreServiceWithFailure dbGenreServiceWithFailure;

    public DBGenreService(DBGenreServiceWithFailure dbGenreServiceWithFailure) {
        this.dbGenreServiceWithFailure = dbGenreServiceWithFailure;
    }

    public Optional<DBGenre> addGenre(DBGenre dbGenre) {
        return dbGenreServiceWithFailure.addGenre(Objects.requireNonNull(dbGenre));
    }

    public void removeGenre(DBGenre dbGenre) {
        dbGenreServiceWithFailure.removeGenre(Objects.requireNonNull(dbGenre));
    }

    public Optional<DBGenre> getGenre(DBGenre dbGenre) {
        return dbGenreServiceWithFailure.getGenre(Objects.requireNonNull(dbGenre));
    }

    public List<DBGenre> getAllGenres() {
        return dbGenreServiceWithFailure.getAllGenres();
    }

    public Optional<DBGenre> findGenreByName(String genreName) {
        return dbGenreServiceWithFailure.findGenreByName(Objects.requireNonNull(genreName));
    }
}
