package fr.uge.booqin.data.bookinstance;

import fr.uge.booqin.data.book.DBBook;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public interface DBBookInstanceRepository extends CrudRepository<DBBookInstance, Long> {
    @EntityGraph(attributePaths = {"book"})
    Set<DBBookInstance> findAllByBookAndStatus(DBBook dbBook, DBBookInstance.BookStatus status);
}
