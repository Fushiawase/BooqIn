package fr.uge.booqin.component;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public record ValidatedBasketItem(
    @JsonProperty("book")
    Book book,

    @JsonProperty("lender")
    User lender
) {
    public ValidatedBasketItem {
        Objects.requireNonNull(book);
        Objects.requireNonNull(lender);
    }
}
