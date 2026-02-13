package fr.uge.booqin.endpoint.rest;

import fr.uge.booqin.application.CollectionService;
import fr.uge.booqin.application.CommentService;
import fr.uge.booqin.component.Collection;
import fr.uge.booqin.component.CollectionComment;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/collections")
public class CollectionRestController {
    private final CollectionService collectionService;
    private final CommentService commentService;

    public CollectionRestController(CollectionService collectionService, CommentService commentService) {
        this.collectionService = Objects.requireNonNull(collectionService);
        this.commentService = Objects.requireNonNull(commentService);
    }

    @GetMapping("/view")
    public ResponseEntity<Set<Collection>> viewCollections(HttpSession session) {
        String username = session.getAttribute("USERNAME").toString();
        return ResponseEntity.ok(collectionService.findAllByCreator(username));
    }

    @GetMapping("/view/{collectionId}")
    public ResponseEntity<Collection> viewCollection(@PathVariable("collectionId") long collectionId, HttpSession session) {
        Optional<Collection> collectionOptional = collectionService.findById(collectionId);
        String username = (String) session.getAttribute("USERNAME");
        if (collectionOptional.isPresent()) {
            var collection = collectionOptional.get();
            if(!collection.user().username().equals(username) && !collection.visible()){
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            return ResponseEntity.ok(collection);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @PostMapping("/new")
    public ResponseEntity<Collection> newCollection(HttpSession session, @RequestBody Collection collection) {
        String username = session.getAttribute("USERNAME").toString();
        return ResponseEntity.ok(collectionService.save(collection, username));
    }

    @DeleteMapping("/{collectionId}")
    public ResponseEntity<Void> deleteCollection(HttpSession session, @PathVariable Long collectionId) {
        String username = session.getAttribute("USERNAME").toString();
        try {
            collectionService.deleteByUserAndId(collectionId, username);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PostMapping("/{collectionId}/comment/new")
    public ResponseEntity<Void> newComment(
            HttpSession session,
            @PathVariable Long collectionId,
            @RequestBody CollectionComment collectionComment) {
        var username = session.getAttribute("USERNAME").toString();
        var collection = collectionService.findById(collectionId);
        if(collection.isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        commentService.saveCommentIntoCollection(collectionComment, username);
        return ResponseEntity.accepted().build();
    }


}
