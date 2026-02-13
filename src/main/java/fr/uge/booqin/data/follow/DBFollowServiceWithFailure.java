package fr.uge.booqin.data.follow;

import fr.uge.booqin.data.book.DBBook;
import fr.uge.booqin.data.collection.DBCollection;
import fr.uge.booqin.data.user.DBUser;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DBFollowServiceWithFailure {
    private final DBFollowRepository repository;

    public DBFollowServiceWithFailure(DBFollowRepository repository) {
        this.repository = repository;
    }

    public DBFollow followUser(DBUser follower, DBUser target) {
        Optional<DBFollow> existing = repository.findByFollowerAndFollowedUser(follower, target);
        if (existing.isPresent()) {
            return existing.get();
        }
        DBFollow follow = new DBFollow();
        follow.setFollower(follower);
        follow.setFollowedUser(target);
        return repository.save(follow);
    }

    public void unfollowUser(DBUser follower, DBUser target) {
        Optional<DBFollow> existing = repository.findByFollowerAndFollowedUser(follower, target);
        existing.ifPresent(repository::delete);
    }

    public DBFollow followBook(DBUser follower, DBBook book) {
        Optional<DBFollow> existing = repository.findByFollowerAndFollowedBook(follower, book);
        if (existing.isPresent()) {
            return existing.get();
        }
        DBFollow follow = new DBFollow();
        follow.setFollower(follower);
        follow.setFollowedBook(book);
        return repository.save(follow);
    }

    public void unfollowBook(DBUser follower, DBBook book) {
        Optional<DBFollow> existing = repository.findByFollowerAndFollowedBook(follower, book);
        existing.ifPresent(repository::delete);
    }

    public DBFollow followCollection(DBUser follower, DBCollection collection) {
        Optional<DBFollow> existing = repository.findByFollowerAndFollowedCollection(follower, collection);
        if (existing.isPresent()) {
            return existing.get();
        }
        DBFollow follow = new DBFollow();
        follow.setFollower(follower);
        follow.setFollowedCollection(collection);
        return repository.save(follow);
    }

    public void unfollowCollection(DBUser follower, DBCollection collection) {
        Optional<DBFollow> existing = repository.findByFollowerAndFollowedCollection(follower, collection);
        existing.ifPresent(repository::delete);
    }

    public boolean isFollowingUser(DBUser follower, DBUser target) {
        return repository.findByFollowerAndFollowedUser(follower, target).isPresent();
    }
    public boolean isFollowingBook(DBUser follower, DBBook book) {
        return repository.findByFollowerAndFollowedBook(follower, book).isPresent();
    }
    public boolean isFollowingCollection(DBUser follower, DBCollection collection) {
        return repository.findByFollowerAndFollowedCollection(follower, collection).isPresent();
    }

}
