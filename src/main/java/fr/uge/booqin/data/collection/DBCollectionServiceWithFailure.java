package fr.uge.booqin.data.collection;

import fr.uge.booqin.data.book.DBBook;
import jakarta.transaction.Transactional;
import fr.uge.booqin.data.user.DBUser;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
public class DBCollectionServiceWithFailure {
    private final DBCollectionRepository dbCollectionRepository;

    public DBCollectionServiceWithFailure(DBCollectionRepository dbCollectionRepository) {
        this.dbCollectionRepository = Objects.requireNonNull(dbCollectionRepository);
    }

    public Optional<DBCollection> findById(long id){
        return dbCollectionRepository.findById(id);
    }

    public Set<DBCollection> findAllByCreator(DBUser user){
        Objects.requireNonNull(user);
        return dbCollectionRepository.findByCreator(user);
    }

    public DBCollection save(DBCollection dbCollection){
        Objects.requireNonNull(dbCollection);
        return dbCollectionRepository.save(dbCollection);
    }

    public void deleteById(long id){
         dbCollectionRepository.deleteById(id);
    }

    @Transactional
    public void insertBookIntoCollection(long collectionId, DBBook book) {
        var collection = dbCollectionRepository.findById(collectionId);
        collection.ifPresent(col -> col.addBook(book));
    }

    public long totalCount() {
        return dbCollectionRepository.count();
    }

    @Transactional
    public void deleteBookFromCollection(long collectionId, DBBook book) {
        var oCollection = dbCollectionRepository.findById(collectionId);
        oCollection.ifPresent(collection -> {
            collection.getBooks().remove(book);
            dbCollectionRepository.save(collection);
        });
    }

    public Optional<DBCollection> findByIdAndCreator(long id, DBUser user) {
        return dbCollectionRepository.findByIdAndCreator(id, user);
    }

    public void deleteByIdAndCreator(long id, DBUser user) {
        dbCollectionRepository.deleteByIdAndCreator(id, user);
    }
}
