package fr.uge.booqin.data.comment;

import fr.uge.booqin.data.collection.DBCollection;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
public class DBCollectionCommentServiceWithFailure {
    private final DBCollectionCommentRepository dbCollectionCommentRepository;

    public DBCollectionCommentServiceWithFailure(DBCollectionCommentRepository dbCollectionCommentRepository) {
        this.dbCollectionCommentRepository = Objects.requireNonNull(dbCollectionCommentRepository);
    }

    public Set<DBCollectionComment> findAllByDbCollection(DBCollection dbCollection){
        Objects.requireNonNull(dbCollection);
        return dbCollectionCommentRepository.findAllByDbCollection(dbCollection);
    }

    public Set<DBCollectionComment> findAllRootByDbCollectionEager(DBCollection dbCollection){
        return dbCollectionCommentRepository.findAllRootByDbCollectionEager(dbCollection);
    }

    public Optional<DBCollectionComment> findById(long id){
        return dbCollectionCommentRepository.findById(id);
    }

    public void deleteById(long id){
        dbCollectionCommentRepository.deleteById(id);
    }

    public void deleteByDbCollectionId(long id){
        dbCollectionCommentRepository.deleteByDbCollectionId(id);
    }

    public void save(DBCollectionComment dbCollectionComment){
        Objects.requireNonNull(dbCollectionComment);
        dbCollectionCommentRepository.save(dbCollectionComment);
    }
}
