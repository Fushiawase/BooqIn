package fr.uge.booqin.component;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Objects;

public record Genre(@NotBlank @Size(max = 50) String name) {
    public Genre {
        Objects.requireNonNull(name);
    }
}
