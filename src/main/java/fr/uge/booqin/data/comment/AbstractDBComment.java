package fr.uge.booqin.data.comment;

import fr.uge.booqin.data.user.DBUser;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@MappedSuperclass
abstract sealed class AbstractDBComment permits DBCollectionComment, DBBookComment {

    @Version
    Long version;

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private DBUser commenter;

    @Column(nullable = false)
    private String content;

    @Column(nullable = false, updatable = false)
    private LocalDateTime creationDate = LocalDateTime.now();

    public AbstractDBComment() {
    }

    AbstractDBComment(DBUser commenter, String content) {
        this.commenter = Objects.requireNonNull(commenter);
        this.content = Objects.requireNonNull(content);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = Objects.requireNonNull(id);
    }

    public DBUser getCommenter() {
        return commenter;
    }

    public void setCommenter(DBUser commenter) {
        this.commenter = Objects.requireNonNull(commenter);
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = Objects.requireNonNull(content);
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = Objects.requireNonNull(creationDate);
    }

    @Override
    public String toString() {
        return "id = " + id + ", content = " + content + "commenter = " + commenter + ", createdDate = " + creationDate;
    }
}
