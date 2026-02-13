package fr.uge.booqin.endpoint.light;

import fr.uge.booqin.application.*;
import fr.uge.booqin.component.Collection;
import fr.uge.booqin.component.CollectionComment;
import jakarta.servlet.http.HttpSession;
import fr.uge.booqin.data.vote.DBVoteService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/web/collections")
public class CollectionController {
    private final CollectionService collectionService;
    private final CommentService commentService;
    private final UserService userService;
    private final FollowService followService;
    private final VoteService voteService;


    public CollectionController(CollectionService collectionService, CommentService commentService, UserService userService, FollowService followService, VoteService voteService){
        this.collectionService = collectionService;
        this.commentService = commentService;
        this.userService = userService;
        this.followService = followService;
        this.voteService = voteService;
    }

    @GetMapping("/new")
    public String newCollectionForm(Model model){
        model.addAttribute("collectionAttribute", Collection.emptyCollection());
        return "collections/new-collection";
    }

    @GetMapping("/view")
    public String viewCollections(Model model, HttpSession session){
        String username = session.getAttribute("USERNAME").toString();
        var allCollections = collectionService.findAllByCreator(username);
        model.addAttribute("collections", allCollections);
        return "collections/all-collections-view";
    }

    @PostMapping("/new")
    public String processForm(@ModelAttribute("collectionAttribute") @Valid Collection collection,
                              BindingResult bindingResult,
                              HttpSession session){

        if(bindingResult.hasErrors())
            return "collections/new-collection";

        String username = session.getAttribute("USERNAME").toString();
        collectionService.save(collection, username);
        return "redirect:/web/collections/view";
    }

    @PostMapping("/delete/{collectionId}")
    public String deleteCollection(@PathVariable("collectionId") String id, HttpSession session){
        var username = session.getAttribute("USERNAME").toString();
        collectionService.deleteByUserAndId(Long.parseLong(id), username);
        return "redirect:/web/collections/view";
    }

    @GetMapping("/view/{collectionId}")
    public String viewCollection(Model model, @PathVariable("collectionId") long collectionId, HttpServletRequest request){
        var collection = collectionService.findById(collectionId).orElseThrow(IllegalStateException::new);
        model.addAttribute("collection", collection);
        var comments = commentService.findAllRootByDbCollectionEager(collection);
        model.addAttribute("rootComments", comments);
        boolean isFollowing = false;
        var currentUserName = (String) request.getSession().getAttribute("USERNAME");
        if (currentUserName != null) {
            var currentUserOpt = userService.getUserByName(currentUserName);
            if (currentUserOpt.isPresent()) {
                isFollowing = followService.isFollowingCollection(currentUserOpt.get(), collectionId);
            }
        }
        model.addAttribute("isFollowing", isFollowing);
        return "collections/collection-view";
    }

    @PostMapping("/{collectionId}/comment/new")
    public String newComment(@RequestParam(value = "parentId", required = false) Long parentId,
                             @PathVariable("collectionId") long collectionId,
                             @ModelAttribute("commentAttribute") @Valid CollectionComment collectionComment,
                             BindingResult bindingResult,
                             HttpSession session){

        var collection = collectionService.findById(collectionId).orElseThrow(IllegalStateException::new);
        if(bindingResult.hasErrors()) {
            return "redirect:/web/collections/view/" + collection.id();
        }
        var username = session.getAttribute("USERNAME").toString();
        commentService.saveCommentIntoCollection(collectionComment, collectionId, Optional.ofNullable(parentId), username);
        return "redirect:/web/collections/view/" + collection.id();
    }

    @PostMapping("/{collectionId}/follow")
    public String followCollection(@PathVariable("collectionId") long collectionId,
                                   HttpServletRequest request) {
        var currentUserName = (String) request.getSession().getAttribute("USERNAME");
        if (currentUserName == null) {
            return "redirect:/web/login";
        }
        var currentUserOpt = userService.getUserByName(currentUserName);
        if (currentUserOpt.isEmpty()) {
            return "redirect:/web/login";
        }

        followService.followCollection(currentUserOpt.get(), collectionId);

        return "redirect:/web/collections/view/" + collectionId;
    }

    @PostMapping("/{collectionId}/unfollow")
    public String unfollowCollection(@PathVariable("collectionId") long collectionId,
                                     HttpServletRequest request) {
        var currentUserName = (String) request.getSession().getAttribute("USERNAME");
        if (currentUserName == null) {
            return "redirect:/web/login";
        }
        var currentUserOpt = userService.getUserByName(currentUserName);
        if (currentUserOpt.isEmpty()) {
            return "redirect:/web/login";
        }

        followService.unfollowCollection(currentUserOpt.get(), collectionId);

        return "redirect:/web/collections/view/" + collectionId;
    }

    @PostMapping("/{collectionId}/comment/{commentId}/upvote")
    public String upvoteComment(@PathVariable long collectionId,
                                @PathVariable long commentId,
                                HttpSession session)
    {
        var currentUserName = (String) session.getAttribute("USERNAME");
        if (currentUserName == null) {
            return "redirect:/web/login";
        }
        var currentUserOpt = userService.getUserByName(currentUserName);
        if (currentUserOpt.isEmpty()) {
            return "redirect:/web/login";
        }
        voteService.upvoteComment(currentUserOpt.get(), commentId);
        return "redirect:/web/collections/view/" + collectionId;
    }

    @PostMapping("/{collectionId}/comment/{commentId}/downvote")
    public String downvoteComment(@PathVariable long collectionId,
                                  @PathVariable long commentId,
                                  HttpSession session)
    {
        var currentUserName = (String) session.getAttribute("USERNAME");
        if (currentUserName == null) {
            return "redirect:/web/login";
        }
        var currentUserOpt = userService.getUserByName(currentUserName);
        if (currentUserOpt.isEmpty()) {
            return "redirect:/web/login";
        }
        voteService.downvoteComment(currentUserOpt.get(), commentId);
        return "redirect:/web/collections/view/" + collectionId;
    }

    @PostMapping("/{collectionId}/comment/{commentId}/unvote")
    public String unvoteComment(@PathVariable long collectionId,
                                @PathVariable long commentId,
                                HttpSession session)
    {
        var currentUserName = (String) session.getAttribute("USERNAME");
        if (currentUserName == null) {
            return "redirect:/web/login";
        }
        var currentUserOpt = userService.getUserByName(currentUserName);
        if (currentUserOpt.isEmpty()) {
            return "redirect:/web/login";
        }
        voteService.unvoteComment(currentUserOpt.get(), commentId);
        return "redirect:/web/collections/view/" + collectionId;
    }

    @PostMapping("/{collectionId}/upvote")
    public String upvoteCollection(@PathVariable("collectionId") long collectionId,
                                   HttpServletRequest request)
    {
        var currentUserName = (String) request.getSession().getAttribute("USERNAME");
        if (currentUserName == null) {
            return "redirect:/web/login";
        }
        voteService.upvoteCollection(currentUserName, collectionId);
        return "redirect:/web/collections/view/" + collectionId;
    }

    @PostMapping("/{collectionId}/downvote")
    public String downvoteCollection(@PathVariable("collectionId") long collectionId,
                                     HttpServletRequest request)
    {
        var currentUserName = (String) request.getSession().getAttribute("USERNAME");
        if (currentUserName == null) {
            return "redirect:/web/login";
        }
        voteService.downvoteCollection(currentUserName, collectionId);
        return "redirect:/web/collections/view/" + collectionId;
    }

    @PostMapping("/{collectionId}/unvote")
    public String unvoteCollection(@PathVariable("collectionId") long collectionId,
                                   HttpServletRequest request)
    {
        var currentUserName = (String) request.getSession().getAttribute("USERNAME");
        if (currentUserName == null) {
            return "redirect:/web/login";
        }
        voteService.unvoteCollection(currentUserName, collectionId);
        return "redirect:/web/collections/view/" + collectionId;
    }


}
