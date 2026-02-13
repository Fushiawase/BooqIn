package fr.uge.booqin.data.collection;

import fr.uge.booqin.data.user.DBUser;
import fr.uge.booqin.data.user.DBUserService;
import jakarta.transaction.Transactional;
import fr.uge.booqin.data.book.DBBook;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;



@Service
public class DBCollectionService {
    private final DBUserService dbUserService;
    private final DBCollectionServiceWithFailure dbCollectionServiceWithFailure;

    public DBCollectionService(DBCollectionServiceWithFailure dbCollectionServiceWithFailure, DBUserService dbUserService) {
        this.dbCollectionServiceWithFailure = Objects.requireNonNull(dbCollectionServiceWithFailure);
        this.dbUserService = Objects.requireNonNull(dbUserService);
    }

    public Optional<DBCollection> findById(long id) {
        return dbCollectionServiceWithFailure.findById(id);
    }

    @Transactional
    public Set<DBCollection> findAllByCreator(String username) {
        Objects.requireNonNull(username);
        var creator = dbUserService.getUserByName(username).orElseThrow(IllegalStateException::new);
        return dbCollectionServiceWithFailure.findAllByCreator(creator);
    }

    public DBCollection save(DBCollection dbCollection) {
        Objects.requireNonNull(dbCollection);
        return dbCollectionServiceWithFailure.save(dbCollection);
    }

    public void deleteById(long id) {
        dbCollectionServiceWithFailure.deleteById(id);
    }

    @Retryable(maxAttempts = 5, retryFor = {ObjectOptimisticLockingFailureException.class})
    public void insertBookIntoCollection(long collectionId, DBBook book) {
        dbCollectionServiceWithFailure.insertBookIntoCollection(collectionId, book);
    }

    public void deleteBookFromCollection(long collectionId, DBBook book) {
        dbCollectionServiceWithFailure.deleteBookFromCollection(collectionId, book);
    }

    public long totalCount() {
        return dbCollectionServiceWithFailure.totalCount();
    }

    public Optional<DBCollection> findByIdAndCreator(long id, DBUser user){
        return dbCollectionServiceWithFailure.findByIdAndCreator(id, user);
    }

    public void deleteByIdAndCreator(long id, DBUser user){
        dbCollectionServiceWithFailure.deleteByIdAndCreator(id, user);
    }
}
