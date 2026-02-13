package fr.uge.booqin.data.genre;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class DBGenreServiceWithFailure {
    private final DBGenreRepository dbGenreRepository;

    public DBGenreServiceWithFailure(DBGenreRepository dbGenreRepository) {
        this.dbGenreRepository = dbGenreRepository;
    }

    @Transactional
    public Optional<DBGenre> addGenre(DBGenre genre) {
        Objects.requireNonNull(genre);
        if (dbGenreRepository.existsById(genre.getName())) {
            return Optional.empty();
        }
        return Optional.of(dbGenreRepository.save(Objects.requireNonNull(genre)));
    }

    public Optional<DBGenre> getGenre(DBGenre dbGenre) {
        return dbGenreRepository.findById(Objects.requireNonNull(dbGenre).getName());
    }

    public void removeGenre(DBGenre dbGenre) {
        dbGenreRepository.delete(Objects.requireNonNull(dbGenre));
    }

    public List<DBGenre> getAllGenres() {
        var genresList = new ArrayList<DBGenre>();
        dbGenreRepository.findAll().forEach(genresList::add);
        return genresList;
    }

    public Optional<DBGenre> findGenreByName(String genreName) {
        return dbGenreRepository.findByName(Objects.requireNonNull(genreName));
    }
}
