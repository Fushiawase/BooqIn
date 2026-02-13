package fr.uge.booqin.endpoint.light;

import fr.uge.booqin.application.*;
import fr.uge.booqin.component.Book;
import fr.uge.booqin.component.BookComment;
import fr.uge.booqin.component.dto.ConditionForm;
import fr.uge.booqin.data.bookinstance.DBBookInstance;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

@Controller
public class BookController {

    private final BookService bookService;
    private final FollowService followService;
    private final UserService userService;
    private final VoteService voteService;
    private final CommentService commentService;

    public BookController(BookService bookService, FollowService followService, UserService userService, VoteService voteService, CommentService commentService) {
        this.bookService = bookService;
        this.followService = followService;
        this.userService = userService;
        this.voteService = voteService;
        this.commentService = commentService;
    }

    @GetMapping("/web/books/search")
    public String searchBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) LocalDate dateMin,
            @RequestParam(required = false) LocalDate dateMax,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model,
            HttpServletRequest request
    ) {
        // Add username to the model
        var currentUserName = (String) request.getSession().getAttribute("USERNAME");
        model.addAttribute("username", currentUserName != null ? currentUserName : "");

        int maxSize = 50;
        int safeSize = Math.max(1, Math.min(size, maxSize));
        if (size != safeSize) {
            String redirectUrl = UriComponentsBuilder.fromPath("/web/books/search")
                    .queryParam("title", title)
                    .queryParam("author", author)
                    .queryParam("dateMin", dateMin)
                    .queryParam("dateMax", dateMax)
                    .queryParam("page", page)
                    .queryParam("size", safeSize)
                    .build()
                    .toUriString();
            return "redirect:/" + redirectUrl;
        }
        Pageable pageable = PageRequest.of(page, safeSize);
        Page<Book> bookPage = bookService.searchBooks(title, author, dateMin, dateMax, pageable);

        model.addAttribute("books", bookPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bookPage.getTotalPages());
        model.addAttribute("size", safeSize);

        return "book/books";
    }

    @GetMapping("/web/books/create")
    public String createBook(Model model) {
        model.addAttribute("book", new Book());
        return "book/create-book";
    }

    @PostMapping("/web/books/create")
    public String createBook(@Valid Book book, BindingResult bindingResult, Model model) {
        if(bindingResult.hasErrors()) {
            model.addAttribute("errors", bindingResult.getAllErrors());
            return "book/create-book";
        }
        var isbn = bookService.insertBook(book).orElseThrow().isbn();
        String redirectUrl = UriComponentsBuilder.fromPath("/web/books/details")
                .queryParam("isbn", isbn)
                .build().toUriString();
        return "redirect:/" + redirectUrl;
    }


    @GetMapping("/web/books/details")
    public String bookDetails(
            @RequestParam String isbn,
            Model model,
            HttpServletRequest request
    ) {
        var currentUserName = (String) request.getSession().getAttribute("USERNAME");
        model.addAttribute("username", currentUserName != null ? currentUserName : "");

        Optional<Book> book = bookService.findBookByIsbn(isbn);
        if (book.isEmpty()) {
            model.addAttribute("errorMessage", "Livre introuvable !");
            return "book/error-page";
        }
        Set<BookComment> comments = commentService.findAllRootByDbBookEager(book.get());
        model.addAttribute("book", book.get());
        model.addAttribute("comments", comments);
        model.addAttribute("instancesNb", bookService.findAllByDBBookAndStatus(book.get().isbn(), DBBookInstance.BookStatus.IDLE).size());

        if (currentUserName != null) {
            var currentUserOpt = userService.getUserByName(currentUserName);
            if (currentUserOpt.isPresent()) {
                boolean isFollowing = followService.isFollowingBook(currentUserOpt.get(), isbn);
                model.addAttribute("isFollowing", isFollowing);
            } else {
                model.addAttribute("isFollowing", false);
            }
        } else {
            model.addAttribute("isFollowing", false);
        }

        return "book/book-details";
    }

    @PostMapping("/web/books/addInstance/{isbn}")
    public String addInstance(@PathVariable("isbn") @NotBlank String isbn, @ModelAttribute("condition") @Valid ConditionForm conditionForm, HttpServletRequest request, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "book/error-page";
        }

        var currentUserName = (String) request.getSession().getAttribute("USERNAME");
        if (currentUserName == null)
            return "redirect:/web/login";

        bookService.addBookInstance(isbn, currentUserName, conditionForm.condition());
        return "redirect:/web/books/search";
    }

    @PostMapping("/web/books/{bookIsbn}/comment/new")
    public String newComment(@PathVariable String bookIsbn,
                             @ModelAttribute("commentAttribute") @Valid BookComment bookComment,
                             BindingResult bindingResult,
                             Model model,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {

        var username = session.getAttribute("USERNAME").toString();
        var book = bookService.findBookByIsbn(bookIsbn);
        if (book.isEmpty()) {
            model.addAttribute("errorMessage", "Livre introuvable !");
            return "book/error-page";
        }
        model.addAttribute("book", book.get());
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorComment", "Un commentaire ne peut être vide !");
            return "redirect:/web/books/details";
        }
        commentService.saveCommentIntoBook(book.get(), bookComment, username);
        return "redirect:/web/books/details";
    }


    @PostMapping("/web/books/follow")
    public String followBook(@RequestParam String isbn, HttpServletRequest request) {
        var currentUserName = (String) request.getSession().getAttribute("USERNAME");
        if (currentUserName == null) {
            return "redirect:/web/login";
        }
        var currentUserOpt = userService.getUserByName(currentUserName);
        if (currentUserOpt.isEmpty()) {
            return "redirect:/web/login";
        }
        followService.followBook(currentUserOpt.get(), isbn);
        return "redirect:/web/books/details?isbn=" + isbn;
    }

    @PostMapping("/web/books/unfollow")
    public String unfollowBook(@RequestParam String isbn, HttpServletRequest request) {
        var currentUserName = (String) request.getSession().getAttribute("USERNAME");
        if (currentUserName == null) {
            return "redirect:/web/login";
        }
        var currentUserOpt = userService.getUserByName(currentUserName);
        if (currentUserOpt.isEmpty()) {
            return "redirect:/web/login";
        }
        followService.unfollowBook(currentUserOpt.get(), isbn);
        return "redirect:/web/books/details?isbn=" + isbn;
    }

    @PostMapping("/web/books/{isbn}/upvote")
    public String upvoteBook(@PathVariable String isbn, HttpSession session) {
        var currentUserName = (String) session.getAttribute("USERNAME");
        if (currentUserName == null) {
            return "redirect:/web/login";
        }
        var currentUserOpt = userService.getUserByName(currentUserName);
        if (currentUserOpt.isEmpty()) {
            return "redirect:/web/login";
        }
        voteService.upvoteBook(currentUserOpt.get(), isbn);
        return "redirect:/web/books/details?isbn=" + isbn;
    }

    @PostMapping("/web/books/{isbn}/downvote")
    public String downvoteBook(@PathVariable String isbn, HttpSession session) {
        var currentUserName = (String) session.getAttribute("USERNAME");
        if (currentUserName == null) {
            return "redirect:/web/login";
        }
        var currentUserOpt = userService.getUserByName(currentUserName);
        if (currentUserOpt.isEmpty()) {
            return "redirect:/web/login";
        }

        voteService.downvoteBook(currentUserOpt.get(), isbn);
        return "redirect:/web/books/details?isbn=" + isbn;
    }

    @PostMapping("/web/books/{isbn}/unvote")
    public String unvoteBook(@PathVariable String isbn, HttpSession session) {
        var currentUserName = (String) session.getAttribute("USERNAME");
        if (currentUserName == null) {
            return "redirect:/web/login";
        }
        var currentUserOpt = userService.getUserByName(currentUserName);
        if (currentUserOpt.isEmpty()) {
            return "redirect:/web/login";
        }
        voteService.unvoteBook(currentUserOpt.get(), isbn);
        return "redirect:/web/books/details?isbn=" + isbn;
    }

}