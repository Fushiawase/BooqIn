package fr.uge.booqin.component;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record ValidatedBasket(
    @JsonProperty("username")
    String username,

    @JsonProperty("validatedDate")
    LocalDateTime validatedDate,

    @JsonProperty("items")
    List<ValidatedBasketItem> items
) {
    public ValidatedBasket {
        Objects.requireNonNull(username);
        Objects.requireNonNull(validatedDate);
        Objects.requireNonNull(items);
    }
}
