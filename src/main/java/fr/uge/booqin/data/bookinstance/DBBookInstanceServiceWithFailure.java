package fr.uge.booqin.data.bookinstance;

import fr.uge.booqin.data.book.DBBook;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
public class DBBookInstanceServiceWithFailure {
    private final DBBookInstanceRepository dbBookInstanceRepository;

    public DBBookInstanceServiceWithFailure(DBBookInstanceRepository dbBookInstanceRepository) {
        this.dbBookInstanceRepository = Objects.requireNonNull(dbBookInstanceRepository);
    }

    public Optional<DBBookInstance> save(DBBookInstance dbBookInstance){
        Objects.requireNonNull(dbBookInstance);
        return Optional.of(dbBookInstanceRepository.save(dbBookInstance));
    }

    public Set<DBBookInstance> findAllByDBBookAndStatus(DBBook dbBook, DBBookInstance.BookStatus bookStatus){
        Objects.requireNonNull(dbBook);
        Objects.requireNonNull(bookStatus);
        return dbBookInstanceRepository.findAllByBookAndStatus(dbBook, bookStatus);
    }

    public Optional<DBBookInstance> findById(long id){
        return dbBookInstanceRepository.findById(id);
    }
}
