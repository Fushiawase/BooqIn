package fr.uge.booqin.data.comment;

import fr.uge.booqin.data.book.DBBook;
import fr.uge.booqin.data.collection.DBCollection;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
public class DBBookCommentServiceWithFailure {
    private final DBBookCommentRepository dbBookCommentRepository;

    public DBBookCommentServiceWithFailure(DBBookCommentRepository dbBookCommentRepository) {
        this.dbBookCommentRepository = dbBookCommentRepository;
    }

    public Optional<DBBookComment> findById(long id) {
        return dbBookCommentRepository.findById(id);
    }

    public Set<DBBookComment> findByDbBook(DBBook dbBook) {
        return dbBookCommentRepository.findByDbBook(dbBook);
    }

    public Set<DBBookComment> findAllRootByDbBookEager(DBBook dbBook){
        return dbBookCommentRepository.findByDbBookAndParentIsNull(dbBook);
    }

    public void save(DBBookComment dbBookComment) {
        dbBookCommentRepository.save(dbBookComment);
    }

    public void deleteByDbBook(DBBook dbBook) {
        dbBookCommentRepository.deleteByDbBook(dbBook);
    }
}
