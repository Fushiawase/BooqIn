package fr.uge.booqin.endpoint.rest;

import fr.uge.booqin.data.author.DBAuthor;
import fr.uge.booqin.data.author.DBAuthorRepository;
import fr.uge.booqin.data.book.DBBook;
import fr.uge.booqin.data.book.DBBookRepository;
import fr.uge.booqin.data.book.DBBookService;
import jakarta.transaction.Transactional;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "testUser")
@Transactional
public class BookRestControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private DBBookRepository bookRepository;
    @Autowired
    private DBAuthorRepository authorRepository;
    @Autowired
    private DBBookService dbBookService;

    @BeforeEach
    void cleanDB() {
        bookRepository.deleteAll();
    }

    private MockHttpSession setupSession() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("USERNAME", "testUser");
        return session;
    }

    @Test
    public void getBookByIsbn_ShouldReturnBook() throws Exception {
        DBAuthor author = new DBAuthor("Stephen King");
        authorRepository.save(author);
        DBBook book = new DBBook("9780450411434", "The Shining", List.of(author), LocalDate.of(1977, 1, 28));
        bookRepository.save(book);

        this.mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/books/9780450411434").accept(MediaType.APPLICATION_JSON)).andDo(MockMvcResultHandlers.print()).andExpect(MockMvcResultMatchers.status().isOk()).andExpect(MockMvcResultMatchers.jsonPath("$.isbn").value("9780450411434")).andExpect(MockMvcResultMatchers.jsonPath("$.name").value("The Shining")).andExpect(MockMvcResultMatchers.jsonPath("$.authors[0].fullname").value("Stephen King"));

        assertThat(bookRepository.findBookByIsbn("9780450411434")).isPresent();
    }

    @Test
    public void getBookByIsbn_ShouldReturn404() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/books/9999999999999").accept(MediaType.APPLICATION_JSON)).andDo(MockMvcResultHandlers.print()).andExpect(MockMvcResultMatchers.status().isNotFound()); //  Doit retourner 404
    }

    @Test
    public void searchBooksByFilters_ShouldReturnBooks() throws Exception {
        DBAuthor author = new DBAuthor("George Orwell");
        authorRepository.save(author);
        DBBook book = new DBBook("9780451524935", "1984", List.of(author), LocalDate.of(1949, 6, 8));
        bookRepository.save(book);

        // Effectuer une recherche avancée avec un filtre de date
        this.mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/books/search").param("title", "1984").param("author", "Orwell").param("dateMin", "1940-01-01").param("dateMax", "1950-12-31").accept(MediaType.APPLICATION_JSON)).andDo(MockMvcResultHandlers.print()).andExpect(MockMvcResultMatchers.status().isOk()).andExpect(MockMvcResultMatchers.jsonPath("$.content.length()").value(1)).andExpect(MockMvcResultMatchers.jsonPath("$.content[0].name").value("1984")).andExpect(MockMvcResultMatchers.jsonPath("$.content[0].authors[0].fullname").value("George Orwell"));
    }

    @Test
    public void searchBooksWithoutTitle_ShouldReturnAllBooks() throws Exception {
        DBAuthor author = new DBAuthor("George Orwell");
        authorRepository.save(author);
        DBBook book = new DBBook("9780451524935", "1984", List.of(author), LocalDate.of(1949, 6, 8));
        DBBook book2 = new DBBook("9780451524936", "La Ferme des animaux", List.of(author), LocalDate.of(1945, 8, 17));
        bookRepository.save(book);
        bookRepository.save(book2);
        // Effectuer une recherche avancée avec un filtre de date
        this.mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/books/search").accept(MediaType.APPLICATION_JSON)).andDo(MockMvcResultHandlers.print()).andExpect(MockMvcResultMatchers.status().isOk()).andExpect(MockMvcResultMatchers.jsonPath("$.content.length()").value(2)).andExpect(MockMvcResultMatchers.jsonPath("$.content[0].name").value("1984")).andExpect(MockMvcResultMatchers.jsonPath("$.content[0].authors[0].fullname").value("George Orwell")).andExpect(MockMvcResultMatchers.jsonPath("$.content[0].releaseDate").value("08-06-1949")).andExpect(MockMvcResultMatchers.jsonPath("$.content[1].name").value("La Ferme des animaux")).andExpect(MockMvcResultMatchers.jsonPath("$.content[0].authors[0].fullname").value("George Orwell")).andExpect(MockMvcResultMatchers.jsonPath("$.content[1].releaseDate").value("17-08-1945"));
    }

    @Test
    public void putBook() throws Exception {
        JSONObject content = new JSONObject();
        JSONObject tolkien = new JSONObject();
        tolkien.put("fullname", "J.R.R Tolkien");

        JSONArray authors = new JSONArray().put(tolkien);

        content.put("isbn", "978-2-02-130451-0");
        content.put("name", "Le Seigneur des anneaux");
        content.put("authors", authors);
        content.put("releaseDate", "23-01-2003");

        System.out.println("Sending : " + content);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/books/create").with(csrf()).session(setupSession()).contentType(MediaType.APPLICATION_JSON).content(content.toString())).andDo(MockMvcResultHandlers.print()).andExpect(MockMvcResultMatchers.status().isOk());

        assertEquals(1, dbBookService.totalCount());
        var book = dbBookService.findBooksByName("Le Seigneur des anneaux").getFirst();
        assertThat(book.getName()).isEqualTo("Le Seigneur des anneaux");
        assertThat(book.getAuthors()).hasSize(1);
        assertThat(book.getAuthors().getFirst().getFullName()).isEqualTo("J.R.R Tolkien");
        assertThat(book.getReleaseDate()).isEqualTo(LocalDate.of(2003, 1, 23));
        assertThat(book.getIsbn()).isEqualTo("978-2-02-130451-0");
    }


}
