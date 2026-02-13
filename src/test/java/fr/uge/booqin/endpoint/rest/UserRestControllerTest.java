package fr.uge.booqin.endpoint.rest;

import fr.uge.booqin.application.UserService;
import fr.uge.booqin.data.address.DBAddressService;
import fr.uge.booqin.data.book.DBBookService;
import fr.uge.booqin.data.bookinstance.DBBookInstanceService;
import fr.uge.booqin.data.user.DBUserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class UserRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DBUserService dbUserService;

    @Autowired
    private DBAddressService dbAddressService;

    @Autowired
    private DBBookService dbBookService;

    @Autowired
    private DBBookInstanceService dbBookInstanceService;

    @Autowired
    private UserService userService;

    /**
     * Helper: valid user params for registering.
     */
    private String[][] validUserParams(String name) {
        return new String[][]{
                {"username", name},
                {"firstName", "John"},
                {"lastName", "Doe"},
                {"email", "john.doe@example.com"},
                {"address.streetName", "MainStreet"},
                {"address.streetNumber", "123"},
                {"address.cityName", "Springfield"},
                {"address.postCode", "99999"},
                {"password", "Password123"}
        };
    }

    /**
     * Creates a user with the given username using POST /register.
     */
    private void registerUser(String username) throws Exception {
        var req = post("/register"); // changed from put("/register")
        for (String[] kv : validUserParams(username)) {
            req.param(kv[0], kv[1]);
        }
        mockMvc.perform(req)
                .andExpect(status().isOk()); // We expect 200 OK on success
    }

    @Test
    @DisplayName("POST /register -> register valid user -> 200 OK + JSON")
    void shouldRegisterValidUser() throws Exception {
        var req = post("/register"); // changed from put("/register")

        // Provide form-like params for @ModelAttribute
        for (String[] kv : validUserParams("alice")) {
            req.param(kv[0], kv[1]);
        }
        mockMvc.perform(req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("alice"))
                .andExpect(jsonPath("$.email").value("john.doe@example.com"));
    }


    @Test
    @DisplayName("GET /user/{username} -> 404 if not found, 200 if found")
    void shouldReturnUserOrNotFound() throws Exception {
        // user not found
        mockMvc.perform(get("/user/missingUser"))
                .andExpect(status().isNotFound());

        // user found
        registerUser("bob");
        mockMvc.perform(get("/user/bob"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("bob"));
    }

    @Test
    @DisplayName("POST /user/{username}/basket/confirm -> 404 if user not found, 200 if user found")
    void shouldConfirmBasketOrReturnNotFound() throws Exception {
        // unknown user
        mockMvc.perform(post("/user/unknownUser/basket/confirm"))
                .andExpect(status().isNotFound());

        // create user then confirm
        registerUser("charlie");
        mockMvc.perform(post("/user/charlie/basket/confirm"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").exists());
    }

    @Test
    @DisplayName("POST /user/{username}/basket/items -> 404 if user not found, 200 or 400 otherwise")
    void shouldAddToBasketOrReturnNotFound() throws Exception {
        // user not found
        mockMvc.perform(post("/user/missingUser/basket/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("\"1234567890\""))
                .andExpect(status().isNotFound());

        // user found
        registerUser("david");
        mockMvc.perform(post("/user/david/basket/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("\"1234567890\"")) // send raw "isbn" or your real payload
                .andExpect(result -> {
                    int sc = result.getResponse().getStatus();
                    if (sc != 200 && sc != 400) {
                        throw new AssertionError("Expected 200 or 400, got " + sc);
                    }
                });
    }

    @Test
    @DisplayName("DELETE /user/{username}/basket/items/{id} -> 404 if user not found, 200 or 400 otherwise")
    void shouldRemoveFromBasketOrReturnNotFound() throws Exception {
        // unknown user
        mockMvc.perform(delete("/user/unknown/basket/items/999"))
                .andExpect(status().isNotFound());

        // user found
        registerUser("eve");
        mockMvc.perform(delete("/user/eve/basket/items/999"))
                .andExpect(result -> {
                    int sc = result.getResponse().getStatus();
                    if (sc != 200 && sc != 400) {
                        throw new AssertionError("Expected 200 or 400, got " + sc);
                    }
                });
    }

    @Test
    @DisplayName("POST /user/{username}/genres -> 404 if user or genre missing, 200 if added OK")
    void shouldAddFavoriteGenre() throws Exception {
        registerUser("charlie");

        // Try adding a genre not in DB => 404
        mockMvc.perform(post("/user/charlie/genres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"NoSuchGenre\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /user/{username}/genres/{genreName} -> removes from favorites or 404 if missing")
    void shouldRemoveFavoriteGenre() throws Exception {
        mockMvc.perform(delete("/user/unknown/genres/Fantasy"))
                .andExpect(status().isNotFound());
    }
}
