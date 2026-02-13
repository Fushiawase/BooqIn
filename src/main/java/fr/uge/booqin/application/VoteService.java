package fr.uge.booqin.application;

import fr.uge.booqin.component.User;
import fr.uge.booqin.component.Vote;
import fr.uge.booqin.converter.VoteConverter;
import fr.uge.booqin.data.vote.DBVoteService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class VoteService {

    private final DBVoteService dbVoteService;

    public VoteService(DBVoteService dbVoteService) {
        this.dbVoteService = dbVoteService;
    }

    public Vote upvoteComment(User currentUser, long commentId) {
        var vote = dbVoteService.upvoteBookComment(currentUser.username(), commentId);
        return VoteConverter.convert(vote);
    }

    public void unvoteComment(User currentUser, long commentId) {
        dbVoteService.unvoteBookComment(currentUser.username(), commentId);
    }

    public Vote downvoteComment(User currentUser, long commentId) {
        var vote = dbVoteService.downvoteBookComment(currentUser.username(), commentId);
        return VoteConverter.convert(vote);
    }

    public Vote upvoteBook(User currentUser, String isbn) {
        var vote = dbVoteService.upvoteBook(currentUser.username(), isbn);
        return VoteConverter.convert(vote);
    }

    public Vote downvoteBook(User currentUser, String isbn) {
        var vote = dbVoteService.downvoteBook(currentUser.username(), isbn);
        return VoteConverter.convert(vote);
    }

    public void unvoteBook(User currentUser, String isbn) {
        dbVoteService.unvoteBook(currentUser.username(), isbn);
    }

    public int getBookScore(String isbn) {
        return dbVoteService.computeBookScore(isbn);
    }

    public Optional<Vote> findVoteBook(User currentUser, String isbn) {
        return dbVoteService.findVoteBook(currentUser.username(), isbn)
                .map(VoteConverter::convert);
    }

    public void upvoteCollection(String currentUserName, long collectionId) {
        dbVoteService.upvoteCollection(currentUserName, collectionId);
    }

    public void downvoteCollection(String currentUserName, long collectionId) {
        dbVoteService.downvoteCollection(currentUserName, collectionId);
    }

    public void unvoteCollection(String currentUserName, long collectionId) {
        dbVoteService.unvoteCollection(currentUserName, collectionId);
    }
}
