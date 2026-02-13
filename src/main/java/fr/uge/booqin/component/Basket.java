package fr.uge.booqin.component;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;
import java.util.Set;

public record Basket(@JsonProperty("content") @NotNull Set<BookInstance> content, @JsonProperty("owner") User owner) {
    public Basket {
        Objects.requireNonNull(content);
    }
}
