package fr.uge.booqin.component;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;


public record Book(
        @NotNull
        @JsonProperty("isbn")
        String isbn,

        @NotNull
        @JsonProperty("name")
        String name,

        @NotNull
        @JsonProperty("authors")
        List<Author> authors,

        @JsonProperty("releaseDate")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
        @DateTimeFormat(pattern = "dd-MM-yyyy")
        LocalDate releaseDate,

        @JsonProperty("synopsis")
        String synopsis,

        @JsonProperty("imageUrl")
        String imageUrl
) {
        public Book(){
                this(null, null, null, null, null, null);
        }
}
