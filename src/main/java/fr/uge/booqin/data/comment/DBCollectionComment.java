package fr.uge.booqin.data.comment;

import fr.uge.booqin.data.collection.DBCollection;
import fr.uge.booqin.data.user.DBUser;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public final class DBCollectionComment extends AbstractDBComment {

    @ManyToOne(fetch = FetchType.LAZY)
    private DBCollection dbCollection;

    @ManyToOne
    private DBCollectionComment parent;

    @OneToMany(mappedBy = "parent")
    private Set<DBCollectionComment> replies = new HashSet<>();


    public DBCollectionComment() {
    }

    public DBCollectionComment(DBUser commenter, DBCollection dbCollection, String content) {
        super(commenter, content);
        this.dbCollection = Objects.requireNonNull(dbCollection);
    }

    public DBCollectionComment getParent() {
        return parent;
    }

    public void setParent(DBCollectionComment parent) {
        this.parent = parent;
    }

    public void addReply(DBCollectionComment reply) {
        Objects.requireNonNull(reply);
        replies.add(reply);
        reply.setParent(this);
    }

    public DBCollection getDbCollection() {
        return dbCollection;
    }

    public void setDbCollection(DBCollection dbCollection) {
        this.dbCollection = dbCollection;
    }


    public Set<DBCollectionComment> getReplies() {
        return replies;
    }

    public void setReplies(Set<DBCollectionComment> replies) {
        this.replies = Objects.requireNonNull(replies);
    }

    @Override
    public String toString() {
        return "DBComment{" + super.toString() + "repliesCount = " + replies.size() + '}';
    }
}
