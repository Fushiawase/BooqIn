package fr.uge.booqin.endpoint.light;


import fr.uge.booqin.application.BookService;
import fr.uge.booqin.application.CommentService;
import fr.uge.booqin.application.UserService;
import fr.uge.booqin.component.Book;
import fr.uge.booqin.component.BookComment;
import fr.uge.booqin.component.dto.AddressDTO;
import fr.uge.booqin.component.dto.RegisterDTO;
import fr.uge.booqin.application.UserService;
import fr.uge.booqin.component.Address;
import fr.uge.booqin.component.User;
import fr.uge.booqin.component.dto.AddressDTO;
import fr.uge.booqin.component.dto.RegisterDTO;
import fr.uge.booqin.data.book.DBBook;
import fr.uge.booqin.data.book.DBBookRepository;
import fr.uge.booqin.data.author.DBAuthor;
import fr.uge.booqin.data.author.DBAuthorRepository;
import org.junit.jupiter.api.BeforeEach;
import fr.uge.booqin.data.follow.DBFollowRepository;
import fr.uge.booqin.data.vote.DBVoteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Scanner;

import jakarta.transaction.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "testUser")
@Transactional
public class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DBBookRepository bookRepository;

    @Autowired
    private DBAuthorRepository authorRepository;

    @Autowired
    private DBFollowRepository dbFollowRepository;
    @Autowired
    private DBVoteRepository dbVoteRepository;

    @Autowired
    private CommentService commentService;

    @Autowired
    private BookService bookService;

    @Autowired
    private UserService userService;

    private MockHttpSession setupSession() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("USERNAME", "testUser");
        return session;
    }

    @BeforeEach
    void setUpUser() {
        AddressDTO address = new AddressDTO("e", 1, "f", 2);
        RegisterDTO user = new RegisterDTO(
                "testUser",
                "a",
                "b",
                "c@gmail.com",
                address,
                "d"
        );
        userService.register(user);
    }

    @Test
    public void searchBooks_ShouldReturnBooks() throws Exception {
        DBAuthor author = new DBAuthor("Stephen King");
        authorRepository.save(author);
        DBBook book = new DBBook("9780450411434", "The Shining", List.of(author), LocalDate.of(1977, 1, 28));
        bookRepository.save(book);

        this.mockMvc.perform(MockMvcRequestBuilders
                        .get("/web/books/search")
                        .param("title", "shining")
                        .accept(MediaType.TEXT_HTML))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk()) // Vérifie que le statut est 200
                .andExpect(model().attributeExists("books")) // Vérifie que les livres sont envoyés au modèle
                .andExpect(view().name("book/books")); // Vérifie que la vue rendue est "books"

        assertThat(bookRepository.findByNameContainingIgnoreCase("shining")).isNotEmpty();
    }

    @Test
    public void bookDetails_ShouldReturnBookDetails() throws Exception {
        DBAuthor author = new DBAuthor("J.K.Rowling");
        authorRepository.save(author);
        DBBook book = new DBBook("9780747532699", "Harry Potter and the Philosopher's Stone",List.of(author), LocalDate.of(1997, 6, 26));
        bookRepository.save(book);

        // Effectuer la requête GET sur `/books/details`
        this.mockMvc.perform(MockMvcRequestBuilders
                        .get("/web/books/details")
                        .param("isbn", "9780747532699")
                        .accept(MediaType.TEXT_HTML))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk()) // Vérifie que le statut est 200
                .andExpect(model().attributeExists("book")) // Vérifie que l'attribut "book" est présent
                .andExpect(view().name("book/book-details")); // Vérifie que la vue rendue est "book-details"
    }

    @Test
    public void bookDetails_ShouldReturnErrorPageForNonExistentBook() throws Exception {
        // Requête avec un ISBN inexistant
        this.mockMvc.perform(MockMvcRequestBuilders
                        .get("/web/books/details")
                        .param("isbn", "9999999999999")
                        .accept(MediaType.TEXT_HTML))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk()) // L'application doit gérer l'erreur proprement (et non renvoyer 500)
                .andExpect(model().attributeExists("errorMessage")) // Vérifie que l'attribut "errorMessage" est présent
                .andExpect(view().name("book/error-page")); // Vérifie que la vue rendue est "error-page"
    }


    @Test
    void testNewBookComment() throws Exception {
        DBAuthor author = new DBAuthor("J.K.Rowling");
        authorRepository.save(author);
        DBBook dbbook = new DBBook("9780747532699", "Harry Potter and the Philosopher's Stone",List.of(author), LocalDate.of(1997, 6, 26));
        bookRepository.save(dbbook);

        mockMvc.perform(post("/web/books/{bookIsbn}/comment/new", "9780747532699")
                        .param("content", "This is a test comment")
                        .session(setupSession())
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/web/books/details"));

        Optional<Book> optionalBook = bookService.findBookByIsbn("9780747532699");
        assertTrue(optionalBook.isPresent());
        Book book = optionalBook.get();

        Set<BookComment> comments = commentService.findAllByBook(book);
        assertFalse(comments.isEmpty(), "La liste des commentaires ne doit pas être vide");
        assertThat(comments.size()).isEqualTo(1);
        assertThat(comments).anyMatch(c -> c.content().equals("This is a test comment"));
    }

    @Test
    void testNewBookComment_EmptyContent() throws Exception {
        DBAuthor author = new DBAuthor("J.K.Rowling");
        authorRepository.save(author);
        DBBook dbbook = new DBBook("9780747532699", "Harry Potter and the Philosopher's Stone",
                List.of(author), LocalDate.of(1997, 6, 26));
        bookRepository.save(dbbook);

        mockMvc.perform(post("/web/books/{bookIsbn}/comment/new", "9780747532699")
                        .param("content", "")  // contenu vide pour provoquer une erreur de validation
                        .session(setupSession())
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/web/books/details"))
                .andExpect(flash().attributeExists("errorComment"))
                .andExpect(flash().attribute("errorComment", "Un commentaire ne peut être vide !"));

        Optional<Book> optionalBook = bookService.findBookByIsbn("9780747532699");
        assertTrue(optionalBook.isPresent());
        Book book = optionalBook.get();
        Set<BookComment> comments = commentService.findAllByBook(book);
        assertThat(comments).isEmpty();
    }

    @Test
    void testNewBookComment_Reply() throws Exception {
        DBAuthor author = new DBAuthor("J.K.Rowling");
        authorRepository.save(author);
        DBBook dbbook = new DBBook("9780747532699", "Harry Potter and the Philosopher's Stone",
                List.of(author), LocalDate.of(1997, 6, 26));
        bookRepository.save(dbbook);

        mockMvc.perform(post("/web/books/{bookIsbn}/comment/new", "9780747532699")
                        .param("content", "Commentaire initial")
                        .session(setupSession())
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/web/books/details"));

        Optional<Book> optionalBook = bookService.findBookByIsbn("9780747532699");
        assertTrue(optionalBook.isPresent());
        Book book = optionalBook.get();
        Set<BookComment> comments = commentService.findAllByBook(book);
        assertFalse(comments.isEmpty(), "Le livre doit avoir au moins un commentaire");
        BookComment parentComment = comments.iterator().next();

        mockMvc.perform(post("/web/books/{bookIsbn}/comment/new", "9780747532699")
                        .param("content", "Commentaire de réponse")
                        .param("parentId", parentComment.id().toString())
                        .session(setupSession())
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/web/books/details"));

        Set<BookComment> updatedComments = commentService.findAllByBook(book);
        boolean foundReply = updatedComments.stream()
                .anyMatch(c -> c.parentId().isPresent() && c.parentId().get().equals(parentComment.id())
                        && c.content().equals("Commentaire de réponse"));
        assertTrue(foundReply, "Le commentaire réponse doit avoir le commentaire initial comme parent");
    }


    @Test
    @WithMockUser(username = "follower")
    public void testFollowUnfollowBook() throws Exception {
        AddressDTO addressDTO = new AddressDTO("Rue X", 123, "Paris", 75000);
        RegisterDTO registerDTO = new RegisterDTO("follower", "Bob", "Marley", "bob@ex.com", addressDTO, "pass");
        userService.register(registerDTO);

        DBAuthor author = new DBAuthor("Some Author");
        authorRepository.save(author);
        DBBook dbBook = new DBBook("1234", "My Test Book", List.of(author), LocalDate.of(2020, 1, 1));
        bookRepository.save(dbBook);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("USERNAME", "follower");

        mockMvc.perform(post("/web/books/follow")
                        .param("isbn", "1234")
                        .session(session)
                        .with(csrf()))
                .andExpect(redirectedUrl("/web/books/details?isbn=1234"));

         var allFollows = dbFollowRepository.findAll();
         assertThat(allFollows).hasSize(1);
         var follow = allFollows.iterator().next();
         assertThat(follow.getFollower().getUsername()).isEqualTo("follower");
         assertThat(follow.getFollowedBook().getIsbn()).isEqualTo("1234");

        mockMvc.perform(post("/web/books/unfollow")
                        .param("isbn", "1234")
                        .session(session)
                        .with(csrf()))
                .andExpect(redirectedUrl("/web/books/details?isbn=1234"));

         var after = dbFollowRepository.findAll();
         assertThat(after).isEmpty();
    }

    @Test
    @WithMockUser(username = "voter")
    public void testUpvoteDownvoteUnvoteBook() throws Exception {
        // 1) Créer un user en base
        AddressDTO addressDTO = new AddressDTO("Galactic Road", 42, "MarsCity", 99999);
        RegisterDTO registerDTO = new RegisterDTO("voter", "Vote", "Man", "voter@ex.com", addressDTO, "password");
        userService.register(registerDTO);

        // 2) Créer un livre "isbn=9999"
        DBAuthor author = new DBAuthor("Test Author");
        authorRepository.save(author);
        DBBook dbBook = new DBBook("9999", "Book to Vote", List.of(author), LocalDate.now());
        bookRepository.save(dbBook);

        // 3) Simuler la session => "voter"
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("USERNAME", "voter");

        // 4) Upvote => POST /web/books/{isbn}/upvote
        mockMvc.perform(post("/web/books/{isbn}/upvote", "9999")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/books/details?isbn=9999"));

        // 5) Vérifier en base => 1 vote "UPVOTE"
        var votesAfterUp = dbVoteRepository.findAll();
        assertThat(votesAfterUp).hasSize(1);
        var vote = votesAfterUp.iterator().next();
        assertThat(vote.getVoter().getUsername()).isEqualTo("voter");
        assertThat(vote.getVotedBook().getIsbn()).isEqualTo("9999");
        assertThat(vote.getVoteType().name()).isEqualTo("UPVOTE");

        // 6) Downvote => POST /web/books/{isbn}/downvote
        mockMvc.perform(post("/web/books/{isbn}/downvote", "9999")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/books/details?isbn=9999"));

        // 7) Vérifier => la même row, type=DOWNVOTE
        var votesAfterDown = dbVoteRepository.findAll();
        assertThat(votesAfterDown).hasSize(1);
        vote = votesAfterDown.iterator().next();
        assertThat(vote.getVoteType().name()).isEqualTo("DOWNVOTE");

        // 8) Unvote => POST /web/books/{isbn}/unvote
        mockMvc.perform(post("/web/books/{isbn}/unvote", "9999")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/books/details?isbn=9999"));

        // 9) Vérifier => plus de row
        var votesAfterUnvote = dbVoteRepository.findAll();
        assertThat(votesAfterUnvote).isEmpty();
    }


}