package fr.uge.booqin.data.collection;

import fr.uge.booqin.data.book.DBBook;
import fr.uge.booqin.data.user.DBUser;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public final class DBCollection extends AbstractDBCollection {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private DBUser creator;

    @ManyToMany(fetch = FetchType.LAZY)
    private Set<DBBook> books = new HashSet<>();
    @Column
    private boolean visible;

    public DBCollection() {
        super();
    }

    public DBCollection(DBUser creator, String name, String description, boolean visible) {
        super(name, description);
        this.creator = Objects.requireNonNull(creator);
        this.visible = visible;
    }

    public DBUser getCreator() {
        return creator;
    }

    public boolean getVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public Set<DBBook> getBooks() {
        return books;
    }

    public void setBooks(Set<DBBook> books) {
        this.books = Objects.requireNonNull(books);
    }

    public void addBook(DBBook book) {
        books.add(Objects.requireNonNull(book));
    }
}
