package fr.uge.booqin.endpoint.light;

import fr.uge.booqin.application.CollectionService;
import fr.uge.booqin.application.CommentService;
import fr.uge.booqin.application.UserService;
import fr.uge.booqin.component.Collection;
import fr.uge.booqin.component.CollectionComment;
import fr.uge.booqin.component.User;
import fr.uge.booqin.data.collection.DBCollectionRepository;
import fr.uge.booqin.data.comment.DBCollectionComment;
import fr.uge.booqin.data.follow.DBFollowRepository;
import fr.uge.booqin.data.genre.DBGenreRepository;
import fr.uge.booqin.component.dto.AddressDTO;
import fr.uge.booqin.component.dto.RegisterDTO;
import fr.uge.booqin.data.vote.DBVoteRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.stereotype.Repository;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.Scanner;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

/**
 * Integration tests for CollectionController, using real services and domain classes.
 * We do NOT call comment.parent() because your domain Comment has no parent field,
 * only a Set<Comment> replies to track nested comments.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(username = "LE CHRIST COSMIQUE")
class CollectionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CollectionService collectionService;

    @Autowired
    private CommentService commentService;
    @Autowired
    private UserService userService;

    @Autowired
    private DBFollowRepository dbFollowRepository;
    @Autowired
    private DBVoteRepository dbVoteRepository;

    private MockHttpSession setupSession() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("USERNAME", "LE CHRIST COSMIQUE");
        return session;
    }

    @BeforeEach
    void setUpUser(){
        AddressDTO address = new AddressDTO("La voie lactée", Integer.MAX_VALUE, "Cosmos", Integer.MAX_VALUE);
        RegisterDTO user = new RegisterDTO("LE CHRIST COSMIQUE",
                "Sylvin",
                "Durrif",
                "legrandmonarque@gmail.com",
                address,
                "Bonjour, je suis le Grand Monarque");
        userService.register(user);
    }


    // ------------------------------------------------------------------------------------
    // Collections
    // ------------------------------------------------------------------------------------

    /**
     * Test GET /web/collections/new
     * Ensures the form view is returned with an attribute "collectionAttribute".
     */
    @Test
    void testNewCollectionForm() throws Exception {
        mockMvc.perform(get("/web/collections/new")
                        .session(setupSession()))
                .andExpect(status().isOk())
                .andExpect(view().name("collections/new-collection"))
                .andExpect(model().attributeExists("collectionAttribute"));
    }

    /**
     * Test GET /web/collections/view
     * 1. Create a collection in the DB for "defaultUser".
     * 2. Check the controller returns view "all-collections-view" with the collections in the model.
     */
    @Test
    void testViewCollections() throws Exception {
        // Add a collection via the service
        Collection testCollection = new Collection(null, "Sample", "Description", null, false);
        collectionService.save(testCollection,"LE CHRIST COSMIQUE");

        mockMvc.perform(get("/web/collections/view")
                        .session(setupSession()))
                .andExpect(status().isOk())
                .andExpect(view().name("collections/all-collections-view"))
                .andExpect(model().attributeExists("collections"));
    }

    /**
     * Test POST /web/collections/new with valid data.
     * Expects a redirect to /web/collections/view and the collection to be persisted.
     */
    @Test
    void testProcessForm_Valid() throws Exception {
        mockMvc.perform(post("/web/collections/new")
                .param("name", "New Collection")
                .param("description", "Some description")
                        .param("visible", "true")
                        .with(csrf())
                        .session(setupSession()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/collections/view"));

        // Verify it was actually saved
        Set<Collection> collections = collectionService.findAllByCreator("LE CHRIST COSMIQUE");
        assertThat(collections).extracting(Collection::name).contains("New Collection");
    }

    /**
     * Test POST /web/collections/new with invalid data
     * (e.g., missing 'name' which is required). Expects the same form view "new-collection".
     */
    @Test
    void testProcessForm_Invalid() throws Exception {
        mockMvc.perform(post("/web/collections/new")
                // .param("name", "") // Omit name to trigger @NotBlank / @NotNull
                .param("description", "No name provided")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("collections/new-collection"))
                .andExpect(model().hasErrors());

        // Should not be saved
        assertThat(collectionService.findAllByCreator("LE CHRIST COSMIQUE")).isEmpty();
    }

    /**
     * Test POST /web/collections/delete/{id}.
     * 1. Create a collection.
     * 2. Delete it.
     * 3. Verify it's no longer in the DB.
     */
    @Test
    void testDeleteCollection() throws Exception {
        Collection testCollection = new Collection(null, "DeleteMe", "Description", null, false);
        collectionService.save(testCollection, "LE CHRIST COSMIQUE");

        // Grab it from DB to get the generated ID
        var savedCollections = collectionService.findAllByCreator("LE CHRIST COSMIQUE");
        assertThat(savedCollections).hasSize(1);
        var saved = savedCollections.iterator().next();

        // Perform delete
        mockMvc.perform(post("/web/collections/delete/{id}", saved.id())
                        .with(csrf())
                        .session(setupSession()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/collections/view"));

        // Confirm it is gone
        assertThat(collectionService.findAllByCreator("LE CHRIST COSMIQUE")).isEmpty();
    }

    // ------------------------------------------------------------------------------------
    // Comments
    // ------------------------------------------------------------------------------------

    /**
     * Test POST /web/collections/comment/new/{collectionId} - top-level comment (no parent).
     * Expects the "collection-view" and a new comment saved in DB with an empty 'replies'.
     */
    @Test
    void testNewComment_NoParent() throws Exception {
        // 1. Create a collection
        Collection testCollection = new Collection(null, "Collection for Comments", "Desc", null, false);
        collectionService.save(testCollection, "LE CHRIST COSMIQUE");
        // Retrieve
        var savedCollection = collectionService.findAllByCreator("LE CHRIST COSMIQUE").iterator().next();
        long collId = savedCollection.id();

        // 2. Submit a comment with no parentId
        mockMvc.perform(post("/web/collections/{collectionId}/comment/new", collId)
                .param("content", "A top-level comment")
                        .with(csrf())
                .session(setupSession()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/collections/view/" + savedCollection.id()));

        // 3. Verify
        var comments = commentService.findAllByCollection(savedCollection);
        assertThat(comments).hasSize(1);
        var comment = comments.iterator().next();
        assertThat(comment.content()).isEqualTo("A top-level comment");
        assertThat(comment.replies()).isEmpty(); // It's top-level, so no children here
    }

    /**
     * Test POST /web/collections/comment/new/{collectionId} - reply to an existing comment.
     * We do not call comment.parent() because domain Comment has no parent field;
     * instead, we check that the parent's 'replies' set now contains the new comment.
     */
    @Test
    void testNewComment_WithParent() throws Exception {
        // 1. Create a collection
        Collection testCollection = new Collection(null, "Nested Comments Coll", "Desc", null, false);
        collectionService.save(testCollection, "LE CHRIST COSMIQUE");
        var savedCollection = collectionService.findAllByCreator("LE CHRIST COSMIQUE").iterator().next();

        // 2. Add a top-level comment
        CollectionComment topLevel = new CollectionComment(null, null, savedCollection.id(), "Top comment", null, Set.of(), Optional.empty());
        commentService.saveCommentIntoCollection(topLevel, savedCollection.id(), Optional.empty(), "LE CHRIST COSMIQUE");

        // Re-fetch the top-level comment
        var existingComments = commentService.findAllByCollection(savedCollection);
        assertThat(existingComments).hasSize(1);
        var parentComment = existingComments.iterator().next();

        // 3. Now post a new comment with a parentId
        mockMvc.perform(post("/web/collections/{collectionId}/comment/new", savedCollection.id())
                .param("parentId", String.valueOf(parentComment.id()))
                .param("content", "A reply")
                        .with(csrf())
                .session(setupSession()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/collections/view/" + savedCollection.id()));

        // 4. Verify the parent's 'replies' now includes the new comment
        var updatedComments = commentService.findAllByCollection(savedCollection);
        assertThat(updatedComments).hasSize(2);

        // Re-fetch the parent after storing the child
        var newParent = updatedComments.stream().filter(c -> c.id().equals(parentComment.id())).findFirst().orElseThrow();
        assertThat(newParent.replies()).hasSize(1);
        var reply = newParent.replies().iterator().next();
        assertThat(reply.content()).isEqualTo("A reply");
        assertThat(reply.replies()).isEmpty(); // The reply has no further children
    }

    /**
     * Test POST /web/collections/comment/new/{collectionId} with invalid data
     * (e.g. missing 'content'). The controller is supposed to return "new-collection" on error.
     */
    @Test
    void testNewComment_Invalid() throws Exception {
        // 1. Create a collection
        Collection testCollection = new Collection(null, "Collection for Invalid Comments", "Desc", null, false);
        collectionService.save(testCollection, "LE CHRIST COSMIQUE");
        var savedCollection = collectionService.findAllByCreator("LE CHRIST COSMIQUE").iterator().next();

        // 2. Omit the 'content' param to trigger validation errors (@NotBlank)
        mockMvc.perform(post("/web/collections/{collectionId}/comment/new", savedCollection.id())
                        .with(csrf())
                .session(setupSession()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/collections/view/" + savedCollection.id()));
        // According to your controller logic, if bindingResult.hasErrors(), return "new-collection".

        // 3. Verify DB has no comments
        var comments = commentService.findAllByCollection(savedCollection);
        assertThat(comments).isEmpty();
    }

    @Test
    void testFollowUnfollowCollection() throws Exception {
        // 1. Créer une collection
        Collection collection = new Collection(null, "Collection Follow Test", "Juste pour tester", null, true);
        collectionService.save(collection, "LE CHRIST COSMIQUE");

        // 2. Récupérer l'ID de la collection créée
        long collectionId = collectionService.findAllByCreator("LE CHRIST COSMIQUE")
                .iterator().next().id();

        // 3. Simuler une session avec l'utilisateur courant
        MockHttpSession session = setupSession();

        // 4. POST follow
        mockMvc.perform(post("/web/collections/{id}/follow", collectionId)
                        .with(csrf())
                        .session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/collections/view/" + collectionId));

        // 5. Vérifier qu'un follow existe
        var follows = dbFollowRepository.findAll();
        assertThat(follows).hasSize(1);
        var follow = follows.iterator().next();
        assertThat(follow.getFollower().getUsername()).isEqualTo("LE CHRIST COSMIQUE");
        assertThat(follow.getFollowedCollection().getId()).isEqualTo(collectionId);

        // 6. POST unfollow
        mockMvc.perform(post("/web/collections/{id}/unfollow", collectionId)
                        .with(csrf())
                        .session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/collections/view/" + collectionId));

        // 7. Vérifier que le follow a été supprimé
        var after = dbFollowRepository.findAll();
        assertThat(after).isEmpty();
    }

}
