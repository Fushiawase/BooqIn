package fr.uge.booqin.data.bookinstance;

import fr.uge.booqin.data.book.DBBook;
import fr.uge.booqin.data.user.DBUser;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "book_instance")
public class DBBookInstance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private DBBook book;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private DBUser owner;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borrower_id")
    private DBUser borrower;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BookStatus status = BookStatus.IDLE;
    @Column(name = "creation_date", nullable = false, updatable = false)
    private LocalDateTime creationDate = LocalDateTime.now();
    @Column(name = "last_updated", nullable = false)
    private LocalDateTime lastUpdated = LocalDateTime.now();
    @Column(name = "condition", length = 100)
    private String condition;

    public DBBookInstance() {
    }

    public DBBookInstance(DBBook book, DBUser owner, DBUser borrower, BookStatus status, LocalDateTime creationDate, LocalDateTime lastUpdated, String condition) {
        this.book = Objects.requireNonNull(book);
        this.owner = Objects.requireNonNull(owner);
        this.borrower = borrower;
        this.status = Objects.requireNonNull(status);
        this.creationDate = Objects.requireNonNull(creationDate);
        this.lastUpdated = Objects.requireNonNull(lastUpdated);
        this.condition = Objects.requireNonNull(condition);
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = Objects.requireNonNull(id);
    }

    public DBBook getBook() {
        return book;
    }

    public void setBook(DBBook book) {
        this.book = Objects.requireNonNull(book);
    }

    public DBUser getOwner() {
        return owner;
    }

    public void setOwner(DBUser owner) {
        this.owner = Objects.requireNonNull(owner);
    }

    public DBUser getBorrower() {
        return borrower;
    }

    public void setBorrower(DBUser borrower) {
        this.borrower = borrower;
    }

    public BookStatus getStatus() {
        return status;
    }

    public void setStatus(BookStatus status) {
        this.status = Objects.requireNonNull(status);
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = Objects.requireNonNull(creationDate);
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = Objects.requireNonNull(lastUpdated);
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = Objects.requireNonNull(condition);
    }

    public enum BookStatus {
        IDLE, BEING_SHIPPED, BORROWED, RESERVED
    }
}

