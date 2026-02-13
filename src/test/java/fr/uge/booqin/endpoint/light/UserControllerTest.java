package fr.uge.booqin.endpoint.light;

import fr.uge.booqin.application.GenreService;
import fr.uge.booqin.application.UserService;
import fr.uge.booqin.component.Address;
import fr.uge.booqin.component.Genre;
import org.junit.jupiter.api.Disabled;
import fr.uge.booqin.component.User;
import fr.uge.booqin.component.dto.AddressDTO;
import fr.uge.booqin.component.dto.RegisterDTO;
import fr.uge.booqin.data.follow.DBFollow;
import fr.uge.booqin.data.follow.DBFollowRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc()
@Transactional
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GenreService genreService;

    @Autowired
    private UserService userService;

    @Autowired
    private DBFollowRepository dbFollowRepository;


    @Test
    public void shouldRegisterValidUser() throws Exception {
        mockMvc.perform(post("/web/register")
                        .param("username", "johndoe")
                        .param("firstName", "John")
                        .param("lastName", "Doe")
                        .param("email", "john.doe@example.com")
                        // Address (nested object)
                        .param("address.streetName", "Main Street")
                        .param("address.streetNumber", "123")
                        .param("address.cityName", "Springfield")
                        .param("address.postCode", "98765")
                        // Password
                        .param("password", "MySecretPassword")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("user/user-inscription-result"))
                .andExpect(model().attributeExists("registeredUser"));
    }

    @Test
    @Disabled
    public void shouldNotRegisterInvalidUser() throws Exception {
        mockMvc.perform(post("/web/register")
                        .param("username", "")                // violates @NotBlank
                        .param("firstName", "")               // violates @NotBlank
                        .param("lastName", "")                // violates @NotBlank
                        .param("email", "invalid-email")       // fails @Email
                        // For Address
                        .param("address.streetName", "")       // violates @NotBlank
                        .param("address.streetNumber", "1")    // fails @Positive
                        .param("address.cityName", "")         // violates @NotBlank
                        .param("address.postCode", "1")        // fails @Positive
                        // For password
                        .param("password", "123") // fails @Size(min=6)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("user/user-registration"))
                .andExpect(model().attributeHasErrors("user"));
    }

    @Test
    public void shouldNotRegisterUserTwice() throws Exception {
        // 1) Register the user the first time
        mockMvc.perform(post("/web/register")
                        .param("username", "sammy")
                        .param("firstName", "Sam")
                        .param("lastName", "Sample")
                        .param("email", "sammy@example.com")
                        .param("address.streetName", "Second Street")
                        .param("address.streetNumber", "42")
                        .param("address.cityName", "SampleCity")
                        .param("address.postCode", "11111")
                        .param("password", "Password123")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("user/user-inscription-result"))
                .andExpect(model().attributeExists("registeredUser"));

        // 2) Attempt to register the same user again
        mockMvc.perform(post("/web/register")
                        .param("username", "sammy")
                        .param("firstName", "Sam")
                        .param("lastName", "Sample")
                        .param("email", "sammy@example.com")
                        .param("address.streetName", "Second Street")
                        .param("address.streetNumber", "42")
                        .param("address.cityName", "SampleCity")
                        .param("address.postCode", "11111")
                        .param("password", "Password123")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("user/user-inscription-result"))
                .andExpect(model().attributeDoesNotExist("registeredUser"));
    }

    @Test
    @WithMockUser(username = "sammy")
    public void shouldAddGenreForUser() throws Exception {
        // 1) Insert a genre into the DB so it's "existing"
        genreService.addGenre(new Genre("Fantasy"));
        // 2) Register the user
        mockMvc.perform(post("/web/register")
                        .param("username", "sammy")
                        .param("firstName", "Sam")
                        .param("lastName", "Sample")
                        .param("email", "sammy@example.com")
                        .param("address.streetName", "Second Street")
                        .param("address.streetNumber", "42")
                        .param("address.cityName", "SampleCity")
                        .param("address.postCode", "11111")
                        .param("password", "Password123")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("user/user-inscription-result"))
                .andExpect(model().attributeExists("registeredUser"));

        // 3) Mock user session
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("USERNAME", "sammy");

        // 4) Add the existing genre by name => "Fantasy"
        mockMvc.perform(post("/web/user/genres/add")
                        .session(session)
                        .with(csrf())
                        .param("name", "Fantasy") // newGenre.name
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("user/user-genre-selection"))
                .andExpect(model().attributeExists("addedGenre"));
    }

//    @Test
//    public void shouldNotAddGenreForInvalidUser() throws Exception {
//        // No session => user not logged in => controller returns "user-genre-selection"
//        mockMvc.perform(post("/web/user/genres/add")
//                        .with(csrf())
//                        .param("name", "Sci-Fi")) // newGenre.name
//                .andExpect(status().isOk())
//                .andExpect(view().name("user-genre-selection"))
//                .andExpect(model().attributeDoesNotExist("addedGenre"));
//    }

    @Test
    @WithMockUser(username = "genreuser")
    public void shouldRemoveGenreForUser() throws Exception {
        // 1) Register user
        mockMvc.perform(post("/web/register")
                        .param("username", "genreuser")
                        .param("firstName", "Genre")
                        .param("lastName", "User")
                        .param("email", "genre.user@example.com")
                        .param("address.streetName", "Genre Street")
                        .param("address.streetNumber", "10")
                        .param("address.cityName", "GenreCity")
                        .param("address.postCode", "12345")
                        .param("password", "genrePassword123")
                        .with(csrf()))
                .andExpect(status().isOk());

        // 3) Mock user session
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("USERNAME", "genreuser");

        // ---- Test Setup: Create and associate "Fantasy" with the user ----

        // A) Insert the "Fantasy" genre in DB so it's recognized
        genreService.addGenre(new Genre("Fantasy"));

        // B) Associate the "Fantasy" genre with the user directly in the service layer
        var userOpt = userService.getUserByName("genreuser");
        userOpt.ifPresent(user -> userService.selectGenre(user, new Genre("Fantasy")));

        // ---- Now the user has "Fantasy"; removing it should succeed ----

        // 3) Remove the genre via the endpoint
        mockMvc.perform(post("/web/user/genres/remove")
                        .session(session)
                        .with(csrf())
                        .param("name", "Fantasy"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/user-genre-selection"))
                .andExpect(model().attributeExists("removedGenre"));
    }

    @Test
    @WithMockUser(username = "genreuser")
    public void shouldNotRemoveNonexistentGenre() throws Exception {
        // 1) Register + login
        mockMvc.perform(post("/web/register")
                        .param("username", "genreuser")
                        .param("firstName", "Genre")
                        .param("lastName", "User")
                        .param("email", "genre.user@example.com")
                        .param("address.streetName", "Genre Street")
                        .param("address.streetNumber", "10")
                        .param("address.cityName", "GenreCity")
                        .param("address.postCode", "12345")
                        .param("password", "genrePassword123")
                        .with(csrf()))
                .andExpect(status().isOk());

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("USERNAME", "genreuser");

        // 2) Attempt to remove a genre the user doesn't have => controller returns "user-genre-selection"
        mockMvc.perform(post("/web/user/genres/remove")
                        .session(session)
                        .with(csrf())
                        .param("name", "NonexistentGenre"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/user-genre-selection"))
                .andExpect(model().attributeDoesNotExist("removedGenre"));
    }

    @Test
    @WithMockUser(username = "follower")
    public void testFollowUser_thenUnfollow() throws Exception {
        AddressDTO followerAddress = new AddressDTO("La voie lactée", 123, "Cosmos", 99999);
        RegisterDTO followerDTO = new RegisterDTO("follower", "Follo", "Wer", "follower@ex.com", followerAddress, "password");
        userService.register(followerDTO);

        AddressDTO targetAddress = new AddressDTO("Voie des étoiles", 456, "Galaxie", 88888);
        RegisterDTO targetDTO = new RegisterDTO("target", "Tar", "Get", "target@ex.com", targetAddress, "pass");
        userService.register(targetDTO);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("USERNAME", "follower");

        mockMvc.perform(post("/web/user/{username}/follow", "target")
                        .session(session)
                        .with(csrf()))
                .andExpect(redirectedUrl("/web/user/target"));

         var allFollows = dbFollowRepository.findAll();
         assertThat(allFollows).hasSize(1);
         DBFollow follow = allFollows.iterator().next();
         assertThat(follow.getFollower().getUsername()).isEqualTo("follower");
         assertThat(follow.getFollowedUser().getUsername()).isEqualTo("target");

        mockMvc.perform(post("/web/user/{username}/unfollow", "target")
                        .session(session)
                        .with(csrf()))
                .andExpect(redirectedUrl("/web/user/target"));

         var allFollowsAfter = dbFollowRepository.findAll();
         assertThat(allFollowsAfter).isEmpty();
    }

}
