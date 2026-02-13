package fr.uge.booqin.data.genre;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
public class DBGenre {
    @Id
    @Column
    private String name;

    public DBGenre() {
    }

    public DBGenre(String name) {
        this.name = Objects.requireNonNull(name);
    }

    @Override
    public String toString() {
        return "DBGenre{" + "name='" + name + '\'' + '}';
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name);
    }
}
