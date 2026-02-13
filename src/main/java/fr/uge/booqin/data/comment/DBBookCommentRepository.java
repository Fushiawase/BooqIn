package fr.uge.booqin.data.comment;

import fr.uge.booqin.data.book.DBBook;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Set;

public interface DBBookCommentRepository extends JpaRepository<DBBookComment, Long> {
    Set<DBBookComment> findByDbBook(DBBook dbBook);
    Set<DBBookComment> findByDbBookAndParentIsNull(DBBook dbBook);
    void deleteByDbBook(DBBook dbBook);
}
