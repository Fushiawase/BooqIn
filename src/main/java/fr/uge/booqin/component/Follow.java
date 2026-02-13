package fr.uge.booqin.component;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Follow(
        @JsonProperty("id") Long id,
        @JsonProperty("follower") User follower,
        @JsonProperty("followedUser") User followedUser,
        @JsonProperty("followedBook") Book followedBook,
        @JsonProperty("followedCollection") Collection followedCollection
) {
}