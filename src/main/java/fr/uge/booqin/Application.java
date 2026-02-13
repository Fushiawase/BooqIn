package fr.uge.booqin;


import fr.uge.booqin.application.StripeService;
import fr.uge.booqin.application.TransferProcessor;
import fr.uge.booqin.component.Author;
import fr.uge.booqin.component.Book;
import org.springframework.boot.CommandLineRunner;
import fr.uge.booqin.application.BookService;
import fr.uge.booqin.application.BooksUpdater;
import fr.uge.booqin.application.GoogleBookAPI;
import fr.uge.booqin.application.AuthorsUtils;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@SpringBootApplication
@EnableScheduling
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

  @Bean
  public CommandLineRunner initTransfer(TransferProcessor transferProcessor) {
    return __ -> {
      Thread.ofPlatform().daemon().start(() -> {
        for(;;) {
          try {
            Thread.sleep(StripeService.TRANSFER_INTERVAL_MILLIS);
            transferProcessor.processAllTransfers();
            System.out.println("Transfers processed");
          } catch (InterruptedException e) {
            throw new RuntimeException(e);
          }
        }
      });
    };
  }

    @Bean
    public CommandLineRunner booksUpdates(BookService bookService) {
        return __ -> {
            var booksUpdater = new BooksUpdater(
                    new GoogleBookAPI(),
                    AuthorsUtils.getAmericanNovelistList()
            );

            Thread.ofPlatform().daemon().start(() -> {
                for (;;) {
                    var booksToAdd = booksUpdater.booksToAdd();

                    booksToAdd.forEach(bookService::insertBook);
                    try {
                        Thread.sleep(Duration.of(10, ChronoUnit.MINUTES));
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            });
        };
    }

    @Bean
    public CommandLineRunner addbooks(BookService bookService) {
        return __ -> {
            var book = new Book("feazlefl", "Un bonquin1",
                    List.of(new Author("marc fanous")),
                    LocalDate.of(2020, 11, 23),
                    "Excellent livre", "");

            var book2 = new Book("feazlefzefal", "Un bonquin2",
                    List.of(new Author("marc fanous")),
                    LocalDate.of(2020, 11, 23),
                    "Excellent livre", "");

            var book3 = new Book("feazafzelefl", "Un bonquin3",
                    List.of(new Author("marc fanous")),
                    LocalDate.of(2020, 11, 23),
                    "Excellent livre", "");

      bookService.insertBook(book);
      bookService.insertBook(book2);
      bookService.insertBook(book3);
        };
    }
}