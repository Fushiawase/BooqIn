package fr.uge.booqin.data.validated;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public class DBValidatedBasket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime validatedDate = LocalDateTime.now();

    @Column(nullable = false)
    private String username;

    @OneToMany(mappedBy = "validatedBasket", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<DBValidatedBasketItem> items = new HashSet<>();

    public DBValidatedBasket() {
    }

    public DBValidatedBasket(String username) {
        this.username = Objects.requireNonNull(username);
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getValidatedDate() {
        return validatedDate;
    }

    public void setValidatedDate(LocalDateTime validatedDate) {
        Objects.requireNonNull(validatedDate);
        this.validatedDate = validatedDate;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        Objects.requireNonNull(username);
        this.username = username;
    }

    public Set<DBValidatedBasketItem> getItems() {
        return items;
    }

    public void setItems(Set<DBValidatedBasketItem> items) {
        Objects.requireNonNull(items);
        this.items = items;
    }

    public void addItem(DBValidatedBasketItem item) {
        Objects.requireNonNull(item);
        item.setValidatedBasket(this);
        items.add(item);
    }
}
