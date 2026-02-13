package fr.uge.booqin.data.comment;

import fr.uge.booqin.component.CollectionComment;
import fr.uge.booqin.data.collection.DBCollection;
import fr.uge.booqin.data.collection.DBCollectionService;
import fr.uge.booqin.data.user.DBUserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
public class DBCollectionCommentService {
    private final DBCollectionCommentServiceWithFailure dbCollectionCommentServiceWithFailure;
    private final DBCollectionService dbCollectionService;

    private final DBUserRepository dbUserRepository;

    public DBCollectionCommentService(DBCollectionCommentServiceWithFailure dbCollectionCommentServiceWithFailure, DBCollectionService dbCollectionService, DBUserRepository dbUserRepository) {
        this.dbCollectionCommentServiceWithFailure = Objects.requireNonNull(dbCollectionCommentServiceWithFailure);
        this.dbCollectionService = Objects.requireNonNull(dbCollectionService);
        this.dbUserRepository = Objects.requireNonNull(dbUserRepository);
    }

    @Transactional
    public Set<DBCollectionComment> findAllByDbCollection(long id){
        var dbCollection = dbCollectionService.findById(id).orElseThrow(IllegalStateException::new);
        return dbCollectionCommentServiceWithFailure.findAllByDbCollection(dbCollection);
    }

    public Set<DBCollectionComment> findAllRootByDbCollectionEager(DBCollection dbCollection){
        return dbCollectionCommentServiceWithFailure.findAllRootByDbCollectionEager(dbCollection);
    }

    public Optional<DBCollectionComment> findById(long id){
        return dbCollectionCommentServiceWithFailure.findById(id);
    }

    public void deleteById(long id){
        dbCollectionCommentServiceWithFailure.deleteById(id);
    }

    public void deleteByDbCollectionId(long id){
        dbCollectionCommentServiceWithFailure.deleteByDbCollectionId(id);
    }

    @Transactional
    public void save(DBCollectionComment dbCollectionComment, long collectionId, Optional<Long> parentId, String commenterUsername){
        Objects.requireNonNull(dbCollectionComment);
        Objects.requireNonNull(parentId);
        Objects.requireNonNull(commenterUsername);

        dbCollectionService.findById(collectionId).ifPresentOrElse(dbCollectionComment::setDbCollection, () -> {
            throw new IllegalStateException();
        });
        parentId.flatMap(this::findById).ifPresent(parent -> parent.addReply(dbCollectionComment));
        dbCollectionComment.setCommenter(dbUserRepository.findByUsername(commenterUsername).orElseThrow(IllegalStateException::new));
        dbCollectionCommentServiceWithFailure.save(dbCollectionComment);
    }
}
