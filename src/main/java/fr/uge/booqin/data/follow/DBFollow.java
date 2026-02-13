package fr.uge.booqin.data.follow;

import fr.uge.booqin.data.book.DBBook;
import fr.uge.booqin.data.collection.DBCollection;
import fr.uge.booqin.data.user.DBUser;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.AssertTrue;
import jakarta.persistence.GenerationType;

@Entity
public class DBFollow {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private DBUser follower;
    
    @ManyToOne
    private DBUser followedUser;
    
    @ManyToOne
    private DBBook followedBook;
    
    @ManyToOne
    private DBCollection followedCollection;

    public DBFollow() {
    }

    public DBFollow(DBUser follower,
                    DBUser followedUser,
                    DBBook followedBook,
                    DBCollection followedCollection)
    {
        this.follower = follower;
        this.followedUser = followedUser;
        this.followedBook = followedBook;
        this.followedCollection = followedCollection;
    }


    @AssertTrue(message = "Exactly one of followedUser, followedBook or followedCollection must be non-null")
    private boolean isSingleFollowedTarget() {
        int count = 0;
        if (followedUser != null) count++;
        if (followedBook != null) count++;
        if (followedCollection != null) count++;
        return count == 1;
    }


    public Long getId() { return id; }
    public DBUser getFollower() { return follower; }
    public DBUser getFollowedUser() { return followedUser; }
    public DBBook getFollowedBook() { return followedBook; }
    public DBCollection getFollowedCollection() { return followedCollection; }

    public void setFollower(DBUser follower) {
        this.follower = follower;
    }

    public void setFollowedUser(DBUser followedUser) {
        this.followedUser = followedUser;
    }

    public void setFollowedBook(DBBook followedBook) {
        this.followedBook = followedBook;
    }

    public void setFollowedCollection(DBCollection followedCollection) {
        this.followedCollection = followedCollection;
    }
}
