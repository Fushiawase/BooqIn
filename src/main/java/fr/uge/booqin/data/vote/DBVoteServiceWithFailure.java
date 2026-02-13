package fr.uge.booqin.data.vote;

import fr.uge.booqin.data.book.DBBook;
import fr.uge.booqin.data.collection.DBCollection;
import fr.uge.booqin.data.comment.*;
import fr.uge.booqin.data.user.DBUser;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class DBVoteServiceWithFailure {
    private final DBVoteRepository dbVoteRepository;

    public DBVoteServiceWithFailure(DBVoteRepository dbVoteRepository) {
        this.dbVoteRepository = dbVoteRepository;
    }

    public DBVote voteBookComment(DBUser voter, DBBookComment bc, DBVote.VoteType type) {
        var existing = dbVoteRepository.findByVoterAndVotedBookComment(voter, bc);
        if (existing.isPresent()) {
            var vote = existing.get();
            vote.setVoteType(type);
            return dbVoteRepository.save(vote);
        } else {
            // creation
            var vote = new DBVote(voter, null, bc, null, null, type);
            return dbVoteRepository.save(vote);
        }
    }

    public void unvoteBookComment(DBUser voter, DBBookComment bc) {
        var existing = dbVoteRepository.findByVoterAndVotedBookComment(voter, bc);
        existing.ifPresent(dbVoteRepository::delete);
    }

    public DBVote voteCollectionComment(DBUser voter, DBCollectionComment cc, DBVote.VoteType type) {
        var existing = dbVoteRepository.findByVoterAndVotedCollectionComment(voter, cc);
        if (existing.isPresent()) {
            var vote = existing.get();
            vote.setVoteType(type);
            return dbVoteRepository.save(vote);
        } else {
            var vote = new DBVote(voter, null, null, cc, null, type);
            return dbVoteRepository.save(vote);
        }
    }

    public void unvoteCollectionComment(DBUser voter, DBCollectionComment cc) {
        var existing = dbVoteRepository.findByVoterAndVotedCollectionComment(voter, cc);
        existing.ifPresent(dbVoteRepository::delete);
    }

    public DBVote voteBook(DBUser voter, DBBook book, DBVote.VoteType type) {
        var existing = dbVoteRepository.findByVoterAndVotedBook(voter, book);
        if (existing.isPresent()) {
            var vote = existing.get();
            vote.setVoteType(type);
            return dbVoteRepository.save(vote);
        } else {
            var vote = new DBVote(voter, book,null, null, null, type);
            return dbVoteRepository.save(vote);
        }
    }

    public void unvoteBook(DBUser voter, DBBook book) {
        var existing = dbVoteRepository.findByVoterAndVotedBook(voter, book);
        existing.ifPresent(dbVoteRepository::delete);
    }

    public int computeBookScore(DBBook book) {
        return dbVoteRepository.computeBookScore(book);
    }

    public Optional<DBVote> findVoteBook(DBUser user, DBBook book) {
        return dbVoteRepository.findByVoterAndVotedBook(user, book);
    }

    public DBVote voteCollection(DBUser voter, DBCollection collection, DBVote.VoteType type) {
        var existing = dbVoteRepository.findByVoterAndVotedCollection(voter, collection);
        if (existing.isPresent()) {
            var vote = existing.get();
            vote.setVoteType(type);
            return dbVoteRepository.save(vote);
        } else {
            var vote = new DBVote(voter, null, null, null, collection, type);
            return dbVoteRepository.save(vote);
        }
    }

    public void unvoteCollection(DBUser voter, DBCollection collection) {
        var existing = dbVoteRepository.findByVoterAndVotedCollection(voter, collection);
        existing.ifPresent(dbVoteRepository::delete);
    }

    public int computeCollectionScore(DBCollection collection) {
        return dbVoteRepository.computeCollectionScore(collection);
    }

}
