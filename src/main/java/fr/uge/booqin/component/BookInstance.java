package fr.uge.booqin.component;

import fr.uge.booqin.data.bookinstance.DBBookInstance.BookStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Représentation "métier" (côté application) d'une instance de livre.
 */
public record BookInstance(Long id,
                           @NotNull @Valid Book book,

                           @NotNull @Valid User owner,

                           @Valid User borrower,

                           @NotNull BookStatus status,

                           @NotNull LocalDateTime creationDate,

                           @NotNull LocalDateTime lastUpdated,

                           @NotBlank @Size(max = 100) String condition) {
    public BookInstance {
        Objects.requireNonNull(condition);
    }
}
