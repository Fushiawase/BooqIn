package fr.uge.booqin.component;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


public record Collection(@JsonProperty("id") Long id,

                         @JsonProperty("name") @Size(max = 30, message = "Name of 30 characters maximum is supported") @NotNull(message = "Please provide a name") @NotBlank(message = "Please provide a name") String name,

                         @JsonProperty("description") @Size(max = 200, message = "Description cannot be longer than 200 characters") String description,

                         @JsonProperty("user") User user,
                         @JsonProperty("visible") Boolean visible) {

    public static Collection emptyCollection() {
        return new Collection(null, null, null, null, false);
    }
}

