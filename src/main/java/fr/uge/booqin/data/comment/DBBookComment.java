package fr.uge.booqin.data.comment;

import fr.uge.booqin.data.book.DBBook;
import fr.uge.booqin.data.collection.DBCollection;
import fr.uge.booqin.data.user.DBUser;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public final class DBBookComment extends AbstractDBComment {

    @ManyToOne(fetch = FetchType.LAZY)
    private DBBook dbBook;

    @ManyToOne
    private DBBookComment parent;

    @OneToMany(mappedBy = "parent")
    private Set<DBBookComment> replies = new HashSet<>();


    public DBBookComment() {
    }

    public DBBookComment(DBUser commenter, DBBook dbBook, String content) {
        super(commenter, content);
        this.dbBook = Objects.requireNonNull(dbBook);
    }

    public DBBookComment getParent() {
        return parent;
    }

    public void setParent(DBBookComment parent) {
        this.parent = parent;
    }

    public void addReply(DBBookComment reply) {
        Objects.requireNonNull(reply);
        replies.add(reply);
        reply.setParent(this);
    }

    public DBBook getDbBook() {
        return dbBook;
    }

    public void setDbBook(DBBook dbBook) {
        this.dbBook = dbBook;
    }

    public Set<DBBookComment> getReplies() {
        return replies;
    }

    public void setReplies(Set<DBBookComment> replies) {
        this.replies = Objects.requireNonNull(replies);
    }

    @Override
    public String toString() {
        return "DBComment{" + super.toString() + "repliesCount = " + replies.size() + '}';
    }
}
