package fr.uge.booqin.converter;

import fr.uge.booqin.component.Follow;
import fr.uge.booqin.data.follow.DBFollow;

import java.util.Objects;

public class FollowConverter {
    public static Follow convert(DBFollow dbFollow) {
        Objects.requireNonNull(dbFollow, "dbFollow cannot be null");
        return new Follow(
                dbFollow.getId(),
                UserConverter.convert(dbFollow.getFollower()),
                dbFollow.getFollowedUser() == null ? null : UserConverter.convert(dbFollow.getFollowedUser()),
                dbFollow.getFollowedBook() == null ? null : BookConverter.toDTO(dbFollow.getFollowedBook()),
                dbFollow.getFollowedCollection() == null ? null : CollectionConverter.convert(dbFollow.getFollowedCollection())
        );
    }

    public static DBFollow convert(Follow follow) {
        Objects.requireNonNull(follow, "follow cannot be null");
        return new DBFollow(
                UserConverter.convert(follow.follower()),
                follow.followedUser() == null ? null : UserConverter.convert(follow.followedUser()),
                follow.followedBook() == null ? null : BookConverter.convert(follow.followedBook()),
                follow.followedCollection() == null ? null : CollectionConverter.convert(follow.followedCollection())
        );
    }
}
