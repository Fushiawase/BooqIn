package fr.uge.booqin.data.author;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
public class DBAuthor {
    @Id
    private String fullName;

    @Version
    Long version;

    public DBAuthor() {
    }

    public DBAuthor(String fullName) {
        this.fullName = Objects.requireNonNull(fullName);
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = Objects.requireNonNull(fullName);
    }

    @Override
    public String toString() {
        return "DBAuthor{" +
                ", fullName='" + fullName + '\'' +
                '}';
    }
}
