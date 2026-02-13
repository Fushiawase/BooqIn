package fr.uge.booqin.data.author;


import fr.uge.booqin.component.Author;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class DBAuthorTest {
    @Autowired
    private DBAuthorService dbAuthorService;


    @Test
    public void insertAuthor() {
        dbAuthorService.insertOrGetAuthor(new Author("Stephen King"));
        assertEquals(1, dbAuthorService.totalCount());
    }

    @Test
    public void insertSeveralAuthors() {
        dbAuthorService.insertOrGetAuthor(new Author("J.R.R Tolkien"));
        dbAuthorService.insertOrGetAuthor(new Author("Victor-Marie Hugo"));
        dbAuthorService.insertOrGetAuthor(new Author("Junji Ito"));
        assertEquals(3, dbAuthorService.totalCount());
    }

    @Test
    public void insertSeveralAuthorsSeveralTimes() {
        dbAuthorService.insertOrGetAuthor(new Author("J.R.R Tolkien"));
        dbAuthorService.insertOrGetAuthor(new Author("Victor-Marie Hugo"));
        dbAuthorService.insertOrGetAuthor(new Author("Junji Ito"));

        dbAuthorService.insertOrGetAuthor(new Author("J.R.R Tolkien"));
        dbAuthorService.insertOrGetAuthor(new Author("Victor-Marie Hugo"));
        dbAuthorService.insertOrGetAuthor(new Author("Junji Ito"));

        dbAuthorService.insertOrGetAuthor(new Author("J.R.R Tolkien"));
        dbAuthorService.insertOrGetAuthor(new Author("Victor-Marie Hugo"));
        dbAuthorService.insertOrGetAuthor(new Author("Junji Ito"));

        assertEquals(3, dbAuthorService.totalCount());
    }

    @Test
    public void concurrencyTest() throws InterruptedException {
        var authors = List.of(new Author("J.R.R Tolkien"), new Author("Victor-Marie Hugo"), new Author("Junji Ito"), new Author("Stephen King"), new Author("Marc Fanous"));
        var threads = new ArrayList<Thread>();
        for (int i = 0; i < 100; i++) {
            var thread=new Thread(() -> {
                for (int j = 0; j < 5; j++) {
                    dbAuthorService.insertOrGetAuthor(authors.get(ThreadLocalRandom.current().nextInt(authors.size())));
                }
            });
            threads.add(thread);
            thread.start();
        }
        for(var thread : threads){
            thread.join();
        }

        assertEquals(authors.size(), dbAuthorService.totalCount());
    }
}
