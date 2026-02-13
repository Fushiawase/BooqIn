package fr.uge.booqin.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.uge.booqin.component.Author;
import fr.uge.booqin.component.Book;
import fr.uge.booqin.component.googlebookapiutils.GoogleBooks;
import fr.uge.booqin.converter.GoogleBooksToBooks;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.StringJoiner;
import java.util.logging.Logger;


@Service
public final class GoogleBookAPI implements BookApiAdapter {
    private static final Logger logger = Logger.getLogger(GoogleBookAPI.class.getName());

    private static final String API_KEY = "key=AIzaSyDVKwxqszrY6ri8_HHWdWtb1rCorW3ba2A";

    private static final String BASE_URL = "https://www.googleapis.com/books/v1";
    private static final String VOLUMES_URL = "/volumes?";

    private static final String RELEVANT_FIELDS =
            "items(volumeInfo/title," +
                    "volumeInfo/publishedDate," +
                    "volumeInfo/authors(*)," +
                    "volumeInfo/industryIdentifiers(identifier))";

    private final HttpClient client = HttpClient.newHttpClient();

    private final ObjectMapper mapper = new ObjectMapper();

    private String getAuthorQuery(Author author) {
        var nameParts = author.fullname().split(" ");
        var builder = new StringJoiner("+");
        Arrays.stream(nameParts).forEach(namePart -> builder.add("inauthor:" + namePart));
        return builder.toString();
    }

    @Override
    public List<Book> getBooksFromAuthor(Author author) throws IOException, InterruptedException {
        var query = "q="+getAuthorQuery(author);
        var request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + VOLUMES_URL + query + "&fields=" + URLEncoder.encode(RELEVANT_FIELDS, StandardCharsets.UTF_8) + "&" + API_KEY))
                .GET()
                .build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofString());

        var contentRaw = mapper.readValue(response.body(), GoogleBooks.class);
        if (contentRaw.items() == null) {
            return Collections.emptyList();
        }
        var content = GoogleBooksToBooks.convert(contentRaw);
        logger.info(content.toString());
        return content;
    }
}
