package fr.uge.booqin.data.bookinstance;

import fr.uge.booqin.data.book.DBBook;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
public class DBBookInstanceService {
    private final DBBookInstanceServiceWithFailure dbBookInstanceServiceWithFailure;

    public DBBookInstanceService(DBBookInstanceServiceWithFailure dbBookInstanceServiceWithFailure) {
        this.dbBookInstanceServiceWithFailure = Objects.requireNonNull(dbBookInstanceServiceWithFailure);
    }

    public Optional<DBBookInstance> save(DBBookInstance dbBookInstance) {
        Objects.requireNonNull(dbBookInstance);
        return dbBookInstanceServiceWithFailure.save(dbBookInstance);
    }

    public Set<DBBookInstance> findAllByDBBookAndStatus(DBBook dbBook, DBBookInstance.BookStatus bookStatus) {
        Objects.requireNonNull(dbBook);
        Objects.requireNonNull(bookStatus);
        return dbBookInstanceServiceWithFailure.findAllByDBBookAndStatus(dbBook, bookStatus);
    }

    public Optional<DBBookInstance> findById(long id) {
        return dbBookInstanceServiceWithFailure.findById(id);
    }
}
