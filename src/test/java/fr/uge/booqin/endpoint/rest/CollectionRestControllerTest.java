package fr.uge.booqin.endpoint.rest;

import fr.uge.booqin.application.CollectionService;
import fr.uge.booqin.application.UserService;
import fr.uge.booqin.component.Address;
import fr.uge.booqin.component.Collection;
import fr.uge.booqin.component.User;
import fr.uge.booqin.component.dto.AddressDTO;
import fr.uge.booqin.component.dto.RegisterDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "testUser")
class CollectionRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private CollectionService collectionService;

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

    private MockHttpSession setupSession() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("USERNAME", "testUser");
        return session;
    }

    @Test
    void testViewCollectionsOk() throws Exception {
        var collection = new Collection(null, "Test Collection", "C'est une collection", null, true);
        collectionService.save(collection, "testUser");

        mockMvc.perform(get("/collections/view")
                        .session(setupSession()))
                .andExpect(status().isOk())
                .andDo(print())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Test Collection"))
                .andExpect(jsonPath("$[0].description").value("C'est une collection"))
                .andExpect(jsonPath("$[0].user.username").value("testUser"))
                .andExpect(jsonPath("$[0].visible").value(true));
    }

    @Test
    void testViewCollectionNotFound() throws Exception {
        mockMvc.perform(get("/collections/view/{collectionId}", 9999)
                        .session(setupSession()))
                .andExpect(status().isNotFound());
    }

    @Test
    void testViewCollectionUnauthorizedIfNotVisible() throws Exception {
        Collection invisible = new Collection(null, "Invisible Title", "Description", null, false);
        Collection saved = collectionService.save(invisible, "testUser");

        Address address = new Address("e", 1, "f", 2);  // Ex. de classe
        User user = new User(
                "someoneElse",
                "a",
                "b",
                "c@gmail.com",
                address);


        MockHttpSession session = new MockHttpSession();
        session.setAttribute("USERNAME", "someoneElse");

        mockMvc.perform(get("/collections/view/{collectionId}", saved.id())
                        .session(session))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Disabled

    void testViewCollectionOk() throws Exception {
        Collection visible = new Collection(null, "Visible Title", "Desc", null, true);
        Collection saved = collectionService.save(visible, "testUser");

        mockMvc.perform(get("/collections/view/{id}", saved.id())
                        .session(setupSession()))
                .andExpect(status().isOk())
                .andDo(print())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Visible Title"))
                .andExpect(jsonPath("$.description").value("Desc"))
                .andExpect(jsonPath("$.user.username").value("testUser"))
                .andExpect(jsonPath("$.visible").value(true));
    }

    @Test
    @Disabled

    void testNewCollectionOk() throws Exception {
        String jsonBody = """
                {
                    "id": null,
                    "name": "My New Collection",
                    "description": "Some desc",
                    "user": null,
                    "visible": true
                }
                """;

        mockMvc.perform(post("/collections/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody)
                        .session(setupSession())
                        .with(csrf()))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("My New Collection"))
                .andExpect(jsonPath("$.description").value("Some desc"))
                .andExpect(jsonPath("$.user.username").value("testUser"))
                .andExpect(jsonPath("$.visible").value(true));
    }

    @Test
    @Disabled
    void testDeleteCollectionOk() throws Exception {
        Collection collection = new Collection(null, "DeleteMe", "Desc", null, false);
        Collection saved = collectionService.save(collection, "testUser");

        assertThat(collectionService.findAllByCreator("testUser").size()).isEqualTo(1);

        mockMvc.perform(delete("/collections/{collectionId}", saved.id())
                        .session(setupSession())
                        .with(csrf()))
                .andExpect(status().isOk());

        assertThat(collectionService.findAllByCreator("testUser").size()).isEqualTo(0);
    }

    @Test
    void testDeleteCollectionNotFound() throws Exception {
        mockMvc.perform(delete("/collections/{collectionId}", 9999)
                        .session(setupSession())
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void testNewCommentOk() throws Exception {
        Collection collection = new Collection(null, "A Collection", "desc", null, true);
        Collection saved = collectionService.save(collection, "testUser");

        String jsonComment = """
                {
                    "id": null,
                    "collectionId": 1,
                    "content": "Collection pouet pouet !"
                }
                """;

        mockMvc.perform(post("/collections/{collectionId}/comment/new", saved.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonComment)
                        .session(setupSession())
                        .with(csrf()))
                .andExpect(status().isAccepted());
    }

    @Test
    void testNewCommentCollectionNotFound() throws Exception {
        String jsonComment = """
                {
                    "id": null,
                    "content": "..."
                }
                """;
        mockMvc.perform(post("/collections/{collectionId}/comment/new", 9999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonComment)
                        .session(setupSession())
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }
}
