package fr.uge.booqin.data.comment;

import fr.uge.booqin.data.collection.DBCollection;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public interface DBCollectionCommentRepository extends CrudRepository<DBCollectionComment, Long> {
    @Query("SELECT c FROM DBCollectionComment c WHERE c.dbCollection = :dbCollection")
    public Set<DBCollectionComment> findAllByDbCollection(DBCollection dbCollection);

    @EntityGraph(attributePaths = {"commenter", "dbCollection", "replies"})
    @Query("SELECT c FROM DBCollectionComment c WHERE c.dbCollection = :dbCollection AND c.parent IS NULL")
    public Set<DBCollectionComment> findAllRootByDbCollectionEager(DBCollection dbCollection);

    public void deleteByDbCollectionId(long id);
}
