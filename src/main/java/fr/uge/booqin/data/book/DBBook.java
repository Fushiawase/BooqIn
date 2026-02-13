package fr.uge.booqin.data.book;

import fr.uge.booqin.data.author.DBAuthor;
import fr.uge.booqin.data.bookinstance.DBBookInstance;
import fr.uge.booqin.data.genre.DBGenre;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.*;

@Entity
public class DBBook {
    @Version
    Long version;
    @Id
    private String isbn;
    @Column(nullable = false)
    private String name;
    @ManyToMany(fetch = FetchType.EAGER)
    private List<DBAuthor> authors = new ArrayList<>();
    @Column
    private LocalDate releaseDate;
    @Column(columnDefinition = "TEXT")
    private String synopsis;
    @Column(columnDefinition = "TEXT")
    private String imageUrl;
    @Column
    @ManyToMany
    private Set<DBGenre> genres = new HashSet<>();
    @Column
    @OneToMany
    private List<DBBookInstance> availableInstances = new ArrayList<>();

    public DBBook() {
    }

    public DBBook(String isbn, String name, LocalDate releaseDate) {
        this.isbn = Objects.requireNonNull(isbn);
        this.name = Objects.requireNonNull(name);
        this.releaseDate = Objects.requireNonNull(releaseDate);
    }

    public DBBook(String isbn, String name, List<DBAuthor> authors, LocalDate releaseDate) {
        this.isbn = Objects.requireNonNull(isbn);
        this.name = Objects.requireNonNull(name);
        this.authors = Objects.requireNonNull(authors);
        this.releaseDate = Objects.requireNonNull(releaseDate);
    }

    public List<DBBookInstance> getAvailableInstances() {
        return availableInstances;
    }

    public void setAvailableInstances(List<DBBookInstance> availableInstances) {
        this.availableInstances = Objects.requireNonNull(availableInstances);
    }

    public Set<DBGenre> getGenres() {
        return genres;
    }

    public void setGenres(Set<DBGenre> genres) {
        this.genres = genres;
    }

    @Override
    public String toString() {
        return "DBBook{" + "isbn='" + isbn + '\'' + ", name='" + name + '\'' + ", authors=" + authors + ", releaseDate=" + releaseDate + ", synopsis='" + synopsis + '\'' + ", imageUrl='" + imageUrl + '\'' + ", genres=" + genres + '}';
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = Objects.requireNonNull(isbn);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name);
    }

    public List<DBAuthor> getAuthors() {
        return authors;
    }

    public void addAuthor(DBAuthor author) {
        authors.add(Objects.requireNonNull(author));
    }

    public void removeAuthor(DBAuthor author) {
        authors.remove(author);
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = Objects.requireNonNull(releaseDate);
    }

    public String getSynopsis() {
        return synopsis;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}
