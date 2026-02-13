package fr.uge.booqin.data.author;

import fr.uge.booqin.component.Author;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

@Service
public class DBAuthorService {
    private final DBAuthorServiceWithFailure dbAuthorServiceWithFailure;

    public DBAuthorService(DBAuthorServiceWithFailure dbAuthorServiceWithFailure) {
        this.dbAuthorServiceWithFailure = dbAuthorServiceWithFailure;
    }

    @Retryable(maxAttempts = 5, retryFor = {ObjectOptimisticLockingFailureException.class, DataIntegrityViolationException.class})
    public DBAuthor insertOrGetAuthor(Author author) {
        return dbAuthorServiceWithFailure.insertOrGetAuthor(author);
    }

    public long totalCount() {
        return dbAuthorServiceWithFailure.totalCount();
    }
}
