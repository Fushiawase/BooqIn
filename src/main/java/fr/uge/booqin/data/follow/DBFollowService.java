package fr.uge.booqin.data.follow;

import fr.uge.booqin.component.User;
import fr.uge.booqin.data.book.DBBookRepository;
import fr.uge.booqin.data.collection.DBCollectionRepository;
import fr.uge.booqin.data.user.DBUserRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Service;

@Service
public class DBFollowService {
    private final DBFollowServiceWithFailure dbFollowServiceWithFailure;
    private final DBUserRepository dbUserRepository;
    private final DBBookRepository dbBookRepository;
    private final DBCollectionRepository dbCollectionRepository;

    public DBFollowService(DBFollowServiceWithFailure dbFollowServiceWithFailure,
                         DBUserRepository dbUserRepository,
                         DBBookRepository dbBookRepository,
                         DBCollectionRepository dbCollectionRepository) {
        this.dbFollowServiceWithFailure = dbFollowServiceWithFailure;
        this.dbUserRepository = dbUserRepository;
        this.dbBookRepository = dbBookRepository;
        this.dbCollectionRepository = dbCollectionRepository;
    }

    @Transactional
    public DBFollow followUser(String followerId, String targetUserId) {
        var dbFollower = dbUserRepository.findById(followerId)
                .orElseThrow(() -> new IllegalStateException("Follower not found"));
        var dbTarget = dbUserRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalStateException("Target user not found"));

        return dbFollowServiceWithFailure.followUser(dbFollower, dbTarget);
    }

    @Transactional
    public void unfollowUser(String followerId, String targetUserId) {
        var dbFollower = dbUserRepository.findById(followerId)
                .orElseThrow(() -> new IllegalStateException("Follower not found"));
        var dbTarget = dbUserRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalStateException("Target user not found"));

        dbFollowServiceWithFailure.unfollowUser(dbFollower, dbTarget);
    }

    @Transactional
    public DBFollow followBook(String followerId, String bookId) {
        var dbFollower = dbUserRepository.findById(followerId)
                .orElseThrow(() -> new IllegalStateException("Follower not found"));
        var dbBook = dbBookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalStateException("Book not found"));

        return dbFollowServiceWithFailure.followBook(dbFollower, dbBook);
    }

    @Transactional
    public void unfollowBook(String followerId, String bookId) {
        var dbFollower = dbUserRepository.findById(followerId)
                .orElseThrow(() -> new IllegalStateException("Follower not found"));
        var dbBook = dbBookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalStateException("Book not found"));

        dbFollowServiceWithFailure.unfollowBook(dbFollower, dbBook);
    }

    @Transactional
    public DBFollow followCollection(String followerId, long collectionId) {
        var dbFollower = dbUserRepository.findById(followerId)
                .orElseThrow(() -> new IllegalStateException("Follower not found"));
        var dbCollection = dbCollectionRepository.findById(collectionId)
                .orElseThrow(() -> new IllegalStateException("Collection not found"));

        return dbFollowServiceWithFailure.followCollection(dbFollower, dbCollection);
    }

    @Transactional
    public void unfollowCollection(String followerId, long collectionId) {
        var dbFollower = dbUserRepository.findById(followerId)
                .orElseThrow(() -> new IllegalStateException("Follower not found"));
        var dbCollection = dbCollectionRepository.findById(collectionId)
                .orElseThrow(() -> new IllegalStateException("Collection not found"));

        dbFollowServiceWithFailure.unfollowCollection(dbFollower, dbCollection);
    }

    @Transactional
    public boolean isFollowingUser(@NotBlank @Size(max = 50) String username, String userToCheckUsername) {
        var dbFollower = dbUserRepository.findById(username);
        var dbTarget = dbUserRepository.findById(userToCheckUsername);
        if (dbFollower.isEmpty() || dbTarget.isEmpty()) {
            return false;
        }
        return dbFollowServiceWithFailure.isFollowingUser(dbFollower.get(), dbTarget.get());
    }

    @Transactional
    public boolean isFollowingBook(@NotBlank @Size(max = 50) String username, String isbn) {
        var dbFollower = dbUserRepository.findById(username)
                .orElseThrow(() -> new IllegalStateException("User not found"));
        var dbBook = dbBookRepository.findById(isbn);
        return dbBook.isPresent() &&
                dbFollowServiceWithFailure.isFollowingBook(dbFollower, dbBook.get());
    }

    @Transactional
    public boolean isFollowingCollection(@NotBlank @Size(max = 50) String username, long collectionId) {
        var dbFollower = dbUserRepository.findById(username)
                .orElseThrow(() -> new IllegalStateException("User not found"));
        var dbCollection = dbCollectionRepository.findById(collectionId);
        return dbCollection.isPresent() &&
                dbFollowServiceWithFailure.isFollowingCollection(dbFollower, dbCollection.get());
    }
}
