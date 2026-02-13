package fr.uge.booqin.data.collection;

import jakarta.persistence.*;

import java.util.Objects;

@MappedSuperclass
public sealed abstract class AbstractDBCollection permits DBCollection, DBInstanceCollection {
    @Version
    Long version;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column
    private String description;

    public AbstractDBCollection() {
    }

    public AbstractDBCollection(String name, String description) {
        this.name = Objects.requireNonNull(name);
        this.description = Objects.requireNonNull(description);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = Objects.requireNonNull(id);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = Objects.requireNonNull(description);
    }
}
