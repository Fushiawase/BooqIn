package fr.uge.booqin.endpoint.rest;

import fr.uge.booqin.application.GenreService;
import fr.uge.booqin.component.Genre;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
public class GenreRestController {

    private final GenreService genreService;

    public GenreRestController(GenreService genreService) {
        this.genreService = Objects.requireNonNull(genreService);
    }

    @GetMapping("/genres")
    public ResponseEntity<List<Genre>> getAllGenres() {
        var allGenres = genreService.getAllGenres();
        return ResponseEntity.ok(allGenres);
    }
}
