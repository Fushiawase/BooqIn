package fr.uge.booqin.data.vote;

import fr.uge.booqin.data.book.DBBook;
import fr.uge.booqin.data.collection.DBCollection;
import fr.uge.booqin.data.comment.DBBookComment;
import fr.uge.booqin.data.comment.DBCollectionComment;
import fr.uge.booqin.data.user.DBUser;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DBVoteRepository extends CrudRepository<DBVote, Long> {
    Optional<DBVote> findByVoterAndVotedBook(DBUser voter, DBBook book);

    @Query("SELECT COALESCE(SUM(CASE WHEN v.voteType='UPVOTE' THEN 1 WHEN v.voteType='DOWNVOTE' THEN -1 END),0) FROM DBVote v WHERE v.votedBook = :book")
    int computeBookScore(@Param("book") DBBook book);

    Optional<DBVote> findByVoterAndVotedBookComment(DBUser voter, DBBookComment bc);
    Optional<DBVote> findByVoterAndVotedCollectionComment(DBUser voter, DBCollectionComment cc);

    @Query("SELECT COALESCE(SUM(CASE WHEN v.voteType='UPVOTE' THEN 1 WHEN v.voteType='DOWNVOTE' THEN -1 END),0) FROM DBVote v WHERE v.votedBookComment = :bc")
    int computeBookCommentScore(@Param("bc") DBBookComment bc);

    @Query("SELECT COALESCE(SUM(CASE WHEN v.voteType='UPVOTE' THEN 1 WHEN v.voteType='DOWNVOTE' THEN -1 END),0) FROM DBVote v WHERE v.votedCollectionComment = :cc")
    int computeCollectionCommentScore(@Param("cc") DBCollectionComment cc);

    Optional<DBVote> findByVoterAndVotedCollection(DBUser voter, DBCollection collection);

    @Query("""
       SELECT COALESCE(SUM(
         CASE WHEN v.voteType='UPVOTE' THEN 1 WHEN v.voteType='DOWNVOTE' THEN -1 END
       ),0)
       FROM DBVote v
       WHERE v.votedCollection = :col
    """)
    int computeCollectionScore(@Param("col") DBCollection col);

}

