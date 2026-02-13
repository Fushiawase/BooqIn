package fr.uge.booqin.data.comment;

import fr.uge.booqin.data.book.DBBook;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
public class DBBookCommentService {
    private final DBBookCommentServiceWithFailure dbBookCommentServiceWithFailure;
    public DBBookCommentService(DBBookCommentServiceWithFailure dbBookCommentServiceWithFailure) {
        this.dbBookCommentServiceWithFailure = dbBookCommentServiceWithFailure;
    }

    public Set<DBBookComment> findByDbBook(DBBook dbBook) {
        return dbBookCommentServiceWithFailure.findByDbBook(dbBook);
    }

    public Optional<DBBookComment> findById(long id) {
        return dbBookCommentServiceWithFailure.findById(id);
    }

    public Set<DBBookComment> findAllRootByDbBookEager(DBBook dbBook) {
        return dbBookCommentServiceWithFailure.findAllRootByDbBookEager(dbBook);
    }
    public void save(DBBookComment dbBookComment) {
        dbBookCommentServiceWithFailure.save(dbBookComment);
    }

    public void deleteByDbBook(DBBook dbBook){
        dbBookCommentServiceWithFailure.deleteByDbBook(dbBook);
    }
}
