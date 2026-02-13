package fr.uge.booqin.data.basket;

import fr.uge.booqin.data.bookinstance.DBBookInstance;
import fr.uge.booqin.data.user.DBUser;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public class DBBasket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToMany
    private Set<DBBookInstance> content = new HashSet<>();
    @Column
    private LocalDateTime creationDate = LocalDateTime.now();
    @OneToOne
    private DBUser owner;

    public DBBasket(Set<DBBookInstance> content, DBUser owner) {
        this.content = Objects.requireNonNull(content);
        this.owner = Objects.requireNonNull(owner);
    }

    public DBBasket(DBUser owner) {
        this.owner = Objects.requireNonNull(owner);
    }

    public DBBasket() {
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = Objects.requireNonNull(creationDate);
    }

    public Set<DBBookInstance> getContent() {
        return content;
    }

    public void setContent(Set<DBBookInstance> content) {
        this.content = Objects.requireNonNull(content);
    }

    public DBUser getOwner() {
        return owner;
    }

    public void setOwner(DBUser owner) {
        this.owner = Objects.requireNonNull(owner);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = Objects.requireNonNull(id);
    }

    public void addDBBookInstance(DBBookInstance dbBookInstance) {
        Objects.requireNonNull(dbBookInstance);
        content.add(dbBookInstance);
        dbBookInstance.setBorrower(owner);
        dbBookInstance.setStatus(DBBookInstance.BookStatus.RESERVED);
    }

    public void removeDBBookInstance(DBBookInstance dbBookInstance) {
        Objects.requireNonNull(dbBookInstance);
        content.remove(dbBookInstance);
        dbBookInstance.setBorrower(null);
        dbBookInstance.setStatus(DBBookInstance.BookStatus.IDLE);
    }
}
