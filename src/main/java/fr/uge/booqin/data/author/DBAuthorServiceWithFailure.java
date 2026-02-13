package fr.uge.booqin.data.author;

import fr.uge.booqin.component.Author;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class DBAuthorServiceWithFailure {
    private final DBAuthorRepository dbAuthorRepository;

    public DBAuthorServiceWithFailure(DBAuthorRepository dbAuthorRepository) {
        this.dbAuthorRepository = dbAuthorRepository;
    }

    @Transactional
    public DBAuthor insertOrGetAuthor(Author author) {
        var dbAuthor = dbAuthorRepository.findByFullName(author.fullname());

        if (dbAuthor.isEmpty()) {
            return insertAuthor(author);
        }
        return dbAuthor.orElseThrow();
    }

    private DBAuthor insertAuthor(Author author) {
        System.out.println("Inserting author : " + author);
        var newAuthor = new DBAuthor(author.fullname());
        System.out.println("Inserting newAuthor : " + newAuthor);
        dbAuthorRepository.save(newAuthor);
        return newAuthor;
    }

    public long totalCount() {
        return dbAuthorRepository.count();
    }
}
