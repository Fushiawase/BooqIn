package fr.uge.booqin.data.vote;

import fr.uge.booqin.component.User;
import fr.uge.booqin.data.book.DBBook;
import fr.uge.booqin.data.collection.DBCollection;
import fr.uge.booqin.data.comment.*;
import fr.uge.booqin.data.user.DBUser;
import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;

import java.util.Objects;

@Entity
public class DBVote {

    public static enum VoteType {
        UPVOTE(1),
        DOWNVOTE(-1);

        private final int value;

        VoteType(int i) {
            this.value = i;
        }

        public int getValue() {
            return value;
        }
    };

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(optional=false)
    private DBUser voter;

    @ManyToOne
    private DBBookComment votedBookComment;

    @ManyToOne
    private DBCollectionComment votedCollectionComment;

    @ManyToOne
    private DBCollection votedCollection;

    @ManyToOne
    private DBBook votedBook;

    @Enumerated(EnumType.STRING)
    @Column(name="VOTE", nullable=false)
    private VoteType voteType;

    @Version
    Long version;

    public DBVote() {
    }
    public DBVote(DBUser voter,
                  DBBook book,
                  DBBookComment bc,
                  DBCollectionComment cc,
                  DBCollection col,
                  VoteType type) {
        this.voter = Objects.requireNonNull(voter);
        this.votedBook = book;
        this.votedBookComment = bc;
        this.votedCollectionComment = cc;
        this.votedCollection = col;
        this.voteType = Objects.requireNonNull(type);
    }

    public Long getId() {
        return id;
    }

    public DBUser getVoter() {
        return voter;
    }

    public DBBook getVotedBook() {
        return votedBook;
    }

    public DBBookComment getVotedBookComment() {
        return votedBookComment;
    }

    public DBCollectionComment getVotedCollectionComment() {
        return votedCollectionComment;
    }
    public DBCollection getVotedCollection() { return votedCollection; }

    public void setId(Long id) {
        this.id = Objects.requireNonNull(id);
    }

    public VoteType getVoteType() {
        return voteType;
    }

    public void setVoteType(VoteType vote) {
        this.voteType = Objects.requireNonNull(vote);
    }

    @Override
    public String toString() {
        return "DBVote{" +
                "id=" + id +
                ", vote=" + voteType +
                '}';
    }

    @AssertTrue(message="Exactly one target must be non-null.")
    private boolean hasSingleTarget() {
        int count = 0;
        if (votedBook != null) count++;
        if (votedBookComment != null) count++;
        if (votedCollectionComment != null) count++;
        if (votedCollection != null) count++;
        return count == 1;
    }
}
