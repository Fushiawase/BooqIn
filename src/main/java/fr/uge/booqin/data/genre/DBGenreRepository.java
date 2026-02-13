package fr.uge.booqin.data.genre;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DBGenreRepository extends CrudRepository<DBGenre, String> {
    Optional<DBGenre> findByName(String name);
}
