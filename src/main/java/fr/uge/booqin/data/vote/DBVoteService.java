package fr.uge.booqin.data.vote;

import fr.uge.booqin.data.book.DBBookRepository;
import fr.uge.booqin.data.collection.DBCollectionRepository;
import fr.uge.booqin.data.comment.DBBookCommentRepository;
import fr.uge.booqin.data.comment.DBCollectionCommentRepository;
import fr.uge.booqin.data.user.DBUserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class DBVoteService {
    private final DBVoteServiceWithFailure dbVoteServiceWithFailure;
    private final DBUserRepository userRepo;
    private final DBBookRepository bookRepo;
    private final DBCollectionCommentRepository collCommentRepo;
    private final DBBookCommentRepository bookCommentRepo;
    private final DBCollectionRepository collRepo;

    public DBVoteService(DBVoteServiceWithFailure dbVoteServiceWithFailure, DBUserRepository userRepo, DBBookRepository bookRepo, DBCollectionCommentRepository collCommentRepo, DBBookCommentRepository bookCommentRepo, DBCollectionRepository collRepo) {
        this.dbVoteServiceWithFailure = dbVoteServiceWithFailure;
        this.userRepo = userRepo;
        this.collCommentRepo = collCommentRepo;
        this.bookCommentRepo = bookCommentRepo;
        this.bookRepo = bookRepo;
        this.collRepo = collRepo;
    }

    @Transactional
    public DBVote upvoteBook(String voterUsername, String bookIsbn) {
        var dbVoter = userRepo.findById(voterUsername).orElseThrow();
        var dbBook = bookRepo.findById(bookIsbn).orElseThrow();
        return dbVoteServiceWithFailure.voteBook(dbVoter, dbBook, DBVote.VoteType.UPVOTE);
    }

    @Transactional
    public DBVote downvoteBook(String voterUsername, String bookIsbn) {
        var dbVoter = userRepo.findById(voterUsername).orElseThrow();
        var dbBook = bookRepo.findById(bookIsbn).orElseThrow();
        return dbVoteServiceWithFailure.voteBook(dbVoter, dbBook, DBVote.VoteType.DOWNVOTE);
    }

    @Transactional
    public void unvoteBook(String voterUsername, String bookIsbn) {
        var dbVoter = userRepo.findById(voterUsername).orElseThrow();
        var dbBook = bookRepo.findById(bookIsbn).orElseThrow();
        dbVoteServiceWithFailure.unvoteBook(dbVoter, dbBook);
    }

    @Transactional
    public int computeBookScore(String bookIsbn) {
        var dbBook = bookRepo.findById(bookIsbn).orElseThrow();
        return dbVoteServiceWithFailure.computeBookScore(dbBook);
    }

    @Transactional
    public Optional<DBVote> findVoteBook(String username, String isbn) {
        var dbUser = userRepo.findById(username).orElseThrow();
        var dbBook = bookRepo.findById(isbn).orElseThrow();
        return dbVoteServiceWithFailure.findVoteBook(dbUser, dbBook);
    }

    @Transactional
    public DBVote upvoteBookComment(String voterUsername, long commentId) {
        var dbVoter = userRepo.findById(voterUsername).orElseThrow();
        var dbComment = bookCommentRepo.findById(commentId).orElseThrow();
        return dbVoteServiceWithFailure.voteBookComment(dbVoter, dbComment, DBVote.VoteType.UPVOTE);
    }

    @Transactional
    public DBVote downvoteBookComment(String voterUsername, long commentId) {
        var dbVoter = userRepo.findById(voterUsername).orElseThrow();
        var dbComment = bookCommentRepo.findById(commentId).orElseThrow();
        return dbVoteServiceWithFailure.voteBookComment(dbVoter, dbComment, DBVote.VoteType.DOWNVOTE);
    }

    @Transactional
    public void unvoteBookComment(String voterUsername, long commentId) {
        var dbVoter = userRepo.findById(voterUsername).orElseThrow();
        var dbComment = bookCommentRepo.findById(commentId).orElseThrow();
        dbVoteServiceWithFailure.unvoteBookComment(dbVoter, dbComment);
    }

    @Transactional
    public DBVote upvoteCollection(String voterUsername, long collectionId) {
        var dbVoter = userRepo.findById(voterUsername).orElseThrow();
        var dbCollection = collRepo.findById(collectionId).orElseThrow();
        return dbVoteServiceWithFailure.voteCollection(dbVoter, dbCollection, DBVote.VoteType.UPVOTE);
    }

    @Transactional
    public DBVote downvoteCollection(String voterUsername, long collectionId) {
        var dbVoter = userRepo.findById(voterUsername).orElseThrow();
        var dbCollection = collRepo.findById(collectionId).orElseThrow();
        return dbVoteServiceWithFailure.voteCollection(dbVoter, dbCollection, DBVote.VoteType.DOWNVOTE);
    }

    @Transactional
    public void unvoteCollection(String voterUsername, long collectionId) {
        var dbVoter = userRepo.findById(voterUsername).orElseThrow();
        var dbCollection = collRepo.findById(collectionId).orElseThrow();
        dbVoteServiceWithFailure.unvoteCollection(dbVoter, dbCollection);
    }

    @Transactional
    public int computeCollectionScore(long collectionId) {
        var dbCollection = collRepo.findById(collectionId).orElseThrow();
        return dbVoteServiceWithFailure.computeCollectionScore(dbCollection);
    }

}
