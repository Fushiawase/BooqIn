package fr.uge.booqin.application;

import fr.uge.booqin.component.Follow;
import fr.uge.booqin.component.User;
import fr.uge.booqin.converter.FollowConverter;
import fr.uge.booqin.data.follow.DBFollowService;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class FollowService {

    private final DBFollowService dbFollowService;

    public FollowService(DBFollowService dbFollowService) {
        this.dbFollowService = Objects.requireNonNull(dbFollowService);
    }

    public Follow followUser(User currentUser, String targetUserId) {
        Objects.requireNonNull(currentUser);
        String currentUserId = currentUser.username();
        var dbFollow = dbFollowService.followUser(currentUserId, targetUserId);
        return FollowConverter.convert(dbFollow);
    }

    public void unfollowUser(User currentUser, String targetUserId) {
        Objects.requireNonNull(currentUser);
        dbFollowService.unfollowUser(currentUser.username(), targetUserId);
    }


    public Follow followBook(User currentUser, String bookId) {
        Objects.requireNonNull(currentUser);
        var dbFollow = dbFollowService.followBook(currentUser.username(), bookId);
        return FollowConverter.convert(dbFollow);
    }

    public void unfollowBook(User currentUser, String bookId) {
        Objects.requireNonNull(currentUser);
        dbFollowService.unfollowBook(currentUser.username(), bookId);
    }


    public Follow followCollection(User currentUser, long collectionId) {
        Objects.requireNonNull(currentUser);
        var dbFollow = dbFollowService.followCollection(currentUser.username(), collectionId);
        return FollowConverter.convert(dbFollow);
    }

    public void unfollowCollection(User currentUser, long collectionId) {
        Objects.requireNonNull(currentUser);
        dbFollowService.unfollowCollection(currentUser.username(), collectionId);
    }

    public boolean isFollowingUser(User user, String userToCheckUsername) {
        Objects.requireNonNull(user);
        return dbFollowService.isFollowingUser(user.username(), userToCheckUsername);
    }
    public boolean isFollowingBook(User user, String isbn) {
        Objects.requireNonNull(user);
        return dbFollowService.isFollowingBook(user.username(), isbn);
    }
    public boolean isFollowingCollection(User user, long id) {
        Objects.requireNonNull(user);
        return dbFollowService.isFollowingCollection(user.username(), id);
    }

}
