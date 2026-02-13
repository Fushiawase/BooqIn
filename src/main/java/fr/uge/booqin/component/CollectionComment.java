package fr.uge.booqin.component;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

public record CollectionComment(@JsonProperty("id") Long id,

                                @JsonProperty("commenter") User commenter,

                                @JsonProperty("collectionId") Long collectionId,

                                @JsonProperty("content") @NotNull(message = "Comment cannot be blank") @NotBlank(message = "Comment cannot be blank") String content,

                                @JsonProperty("creationDate") LocalDateTime creationDate,
                                @JsonProperty("replies") Set<CollectionComment> replies,
                                @JsonProperty("parentId") Optional<Long> parentId) {

}
