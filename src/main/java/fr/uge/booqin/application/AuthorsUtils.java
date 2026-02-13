package fr.uge.booqin.application;


import fr.uge.booqin.component.Author;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public final class AuthorsUtils {
    public static List<Author> getAmericanNovelistList() throws IOException {
        return Files.readAllLines(Paths.get("src", "main", "resources", "authors", "authorsClean.txt")).stream()
                .map(line -> {
                    var nameArray = line.split(" ");
                    if (nameArray.length < 2) return new Author(nameArray[0]);
                    return new Author(nameArray[0] + " " + nameArray[1]);
                })
                .toList();
    }

}
