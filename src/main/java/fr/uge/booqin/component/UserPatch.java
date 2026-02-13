package fr.uge.booqin.component;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Objects;

public record UserPatch(@NotBlank @Size(max = 50) String firstName,
                        @NotBlank @Size(max = 50) String lastName,
                        @NotBlank @Size(max = 50) @Email String email) {
    public UserPatch {
        Objects.requireNonNull(firstName);
        Objects.requireNonNull(lastName);
        Objects.requireNonNull(email);
    }
}
