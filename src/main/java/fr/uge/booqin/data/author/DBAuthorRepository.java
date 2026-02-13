package fr.uge.booqin.data.author;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DBAuthorRepository extends CrudRepository<DBAuthor, Long> {
    Optional<DBAuthor> findByFullName(String fullName);
}
