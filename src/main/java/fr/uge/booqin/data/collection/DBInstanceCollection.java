package fr.uge.booqin.data.collection;

import fr.uge.booqin.data.bookinstance.DBBookInstance;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToMany;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public final class DBInstanceCollection extends AbstractDBCollection {
    @ManyToMany(fetch = FetchType.LAZY)
    private Set<DBBookInstance> books = new HashSet<>();

    public Set<DBBookInstance> getBooks() {
        return books;
    }

    public void setBooks(Set<DBBookInstance> books) {
        this.books = Objects.requireNonNull(books);
    }
}

