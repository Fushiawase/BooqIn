package fr.uge.booqin.endpoint.rest;

import fr.uge.booqin.application.BookService;
import fr.uge.booqin.application.CommentService;
import fr.uge.booqin.application.FollowService;
import fr.uge.booqin.application.UserService;
import fr.uge.booqin.application.VoteService;
import fr.uge.booqin.component.Book;
import fr.uge.booqin.component.BookComment;
import jakarta.servlet.http.HttpSession;
import fr.uge.booqin.data.user.DBUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import fr.uge.booqin.data.book.DBBook;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/books")
public class BookRestController {

    private final BookService bookService;
    private final FollowService followService;
    private final VoteService voteService;
    private final UserService userService;
    private final CommentService commentService;

    public BookRestController(BookService bookService,
                              FollowService followService,
                              VoteService voteService,
                              UserService userService, CommentService commentService) {
        this.bookService = Objects.requireNonNull(bookService);
        this.followService = Objects.requireNonNull(followService);
        this.voteService = Objects.requireNonNull(voteService);
        this.userService = Objects.requireNonNull(userService);
        this.commentService = commentService;
    }

    @PostMapping("/create")
    public ResponseEntity<Book> insertBook(@RequestBody Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book can not be null");
        }
        var content = bookService.insertBook(book);

        return ResponseEntity.ok(content.orElseThrow());
    }

    @DeleteMapping("/{id}") //TODO : uniquement les admins devraient pouvoir le faire plustard
    public void deleteBook(@PathVariable String id) {
        bookService.deleteBook(id);
    }

    @GetMapping("/{isbn}")
    public ResponseEntity<Book> getBookByIsbn(@PathVariable String isbn) {
        Optional<Book> book = bookService.findBookByIsbn(isbn);
        return book.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<Page<Book>> searchBooks(
            @RequestParam(required = false) @Size(max = 50) String title,
            @RequestParam(required = false) @Size(max = 50) String author,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateMin,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateMax,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        int maxSize = 50;
        int safeSize = Math.max(1, Math.min(size, maxSize));

        Pageable pageable = PageRequest.of(page, safeSize);
        Page<Book> bookPage = bookService.searchBooks(title, author, dateMin, dateMax, pageable);

        if (bookPage.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(bookPage);
    }

    @GetMapping("/{isbn}/comments")
    public ResponseEntity<Set<BookComment>> getBookComments(@PathVariable("isbn") String isbn) {
        Optional<Book> bookOpt = bookService.findBookByIsbn(isbn);
        if (bookOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        Book book = bookOpt.get();
        Set<BookComment> comments = commentService.findAllRootByDbBookEager(book);
        return ResponseEntity.ok(comments);
    }

    @PostMapping("/{isbn}/comments")
    public ResponseEntity<Void> addBookComment(@PathVariable("isbn") String isbn,
                                                      @RequestBody BookComment comment,
                                                      HttpSession session) {
        String username = session.getAttribute("USERNAME").toString();
        Optional<Book> bookOpt = bookService.findBookByIsbn(isbn);
        if (bookOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        Book book = bookOpt.get();
        commentService.saveCommentIntoBook(book, comment, username);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/{isbn}/follow")
    public ResponseEntity<Void> followBook(@PathVariable String isbn, HttpSession session) {
        var currentUserName = (String) session.getAttribute("USERNAME");
        if (currentUserName == null) {
            return ResponseEntity.status(401).build(); // Unauthorized
        }
        var currentUserOpt = userService.getUserByName(currentUserName);
        if (currentUserOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        followService.followBook(currentUserOpt.get(), isbn);
        return ResponseEntity.ok().build(); // 200 OK
    }

    @DeleteMapping("/{isbn}/follow")
    public ResponseEntity<Void> unfollowBook(@PathVariable String isbn, HttpSession session) {
        var currentUserName = (String) session.getAttribute("USERNAME");
        if (currentUserName == null) {
            return ResponseEntity.status(401).build();
        }
        var currentUserOpt = userService.getUserByName(currentUserName);
        if (currentUserOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        followService.unfollowBook(currentUserOpt.get(), isbn);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{isbn}/upvote")
    public ResponseEntity<Void> upvoteBook(@PathVariable String isbn, HttpSession session) {
        var currentUserName = (String) session.getAttribute("USERNAME");
        if (currentUserName == null) {
            return ResponseEntity.status(401).build();
        }
        var currentUserOpt = userService.getUserByName(currentUserName);
        if (currentUserOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        voteService.upvoteBook(currentUserOpt.get(), isbn);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{isbn}/downvote")
    public ResponseEntity<Void> downvoteBook(@PathVariable String isbn, HttpSession session) {
        var currentUserName = (String) session.getAttribute("USERNAME");
        if (currentUserName == null) {
            return ResponseEntity.status(401).build();
        }
        var currentUserOpt = userService.getUserByName(currentUserName);
        if (currentUserOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        voteService.downvoteBook(currentUserOpt.get(), isbn);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{isbn}/vote")
    public ResponseEntity<Void> unvoteBook(@PathVariable String isbn, HttpSession session) {
        var currentUserName = (String) session.getAttribute("USERNAME");
        if (currentUserName == null) {
            return ResponseEntity.status(401).build();
        }
        var currentUserOpt = userService.getUserByName(currentUserName);
        if (currentUserOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        voteService.unvoteBook(currentUserOpt.get(), isbn);
        return ResponseEntity.ok().build();
    }
}
