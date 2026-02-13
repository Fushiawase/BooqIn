package fr.uge.booqin.data.collection;

import fr.uge.booqin.data.user.DBUser;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface DBCollectionRepository extends CrudRepository<DBCollection, Long> {
    Set<DBCollection> findByCreator(DBUser user);
    Optional<DBCollection> findByIdAndCreator(long id, DBUser user);
    void deleteByIdAndCreator(long id, DBUser user);
}
