package fr.uge.booqin.application;

import fr.uge.booqin.component.Book;
import fr.uge.booqin.component.BookComment;
import fr.uge.booqin.component.Collection;
import fr.uge.booqin.component.CollectionComment;
import fr.uge.booqin.converter.CommentConverter;
import fr.uge.booqin.data.book.DBBookService;
import fr.uge.booqin.data.collection.DBCollectionService;
import fr.uge.booqin.data.comment.DBBookComment;
import fr.uge.booqin.data.comment.DBBookCommentService;
import fr.uge.booqin.data.comment.DBCollectionComment;
import fr.uge.booqin.data.comment.DBCollectionCommentService;
import fr.uge.booqin.data.user.DBUserService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CommentService {
    private final DBCollectionCommentService dbCollectionCommentService;
    private final DBCollectionService dbCollectionService;
    private final DBUserService dbUserService;
    private final DBBookService dbBookService;
    private final DBBookCommentService dbBookCommentService;


    public CommentService(DBCollectionCommentService dbCollectionCommentService, DBCollectionService dbCollectionService, DBUserService dbUserService, DBBookService dbBookService, DBBookCommentService dbBookCommentService) {
        this.dbCollectionCommentService = Objects.requireNonNull(dbCollectionCommentService);
        this.dbCollectionService = Objects.requireNonNull(dbCollectionService);
        this.dbUserService = Objects.requireNonNull(dbUserService);
        this.dbBookService = dbBookService;
        this.dbBookCommentService = dbBookCommentService;
    }

    public Set<CollectionComment> findAllByCollection(Collection collection) {
        Objects.requireNonNull(collection);
        return dbCollectionCommentService.findAllByDbCollection(collection.id()).stream().map(CommentConverter::convert).collect(Collectors.toUnmodifiableSet());
    }

    @Transactional
    public Set<CollectionComment> findAllRootByDbCollectionEager(Collection collection){
        var dbCollection = dbCollectionService.findById(collection.id()).orElseThrow(IllegalStateException::new);
        return dbCollectionCommentService.findAllRootByDbCollectionEager(dbCollection).stream().map(CommentConverter::convert).collect(Collectors.toUnmodifiableSet());
    }

    public void saveCommentIntoCollection(CollectionComment collectionComment, long collectionId, Optional<Long> parentId, String commenterUsername) {
        Objects.requireNonNull(collectionComment);
        Objects.requireNonNull(commenterUsername);
        var user = dbUserService.getUserByName(commenterUsername).orElseThrow(IllegalStateException::new);
        var collection = dbCollectionService.findById(collectionId).orElseThrow(IllegalStateException::new);
        var dbComment = new DBCollectionComment(user, collection, collectionComment.content());
        dbCollectionCommentService.save(dbComment, collectionId, parentId, commenterUsername);
    }

    public void saveCommentIntoCollection(CollectionComment collectionComment, String username) {
        saveCommentIntoCollection(collectionComment, collectionComment.collectionId(), collectionComment.parentId(), username);
    }

    @Transactional
    public Set<BookComment> findAllByBook(Book book) {
        Objects.requireNonNull(book);
        var dbBook = dbBookService.findBookByIsbn(book.isbn()).orElseThrow(IllegalStateException::new);
        return dbBookCommentService.findByDbBook(dbBook).stream().map(CommentConverter::convert).collect(Collectors.toUnmodifiableSet());
    }

    @Transactional
    public Set<BookComment> findAllRootByDbBookEager(Book book){
        var dbBook = dbBookService.findBookByIsbn(book.isbn()).orElseThrow(IllegalStateException::new);
        return dbBookCommentService.findAllRootByDbBookEager(dbBook).stream().map(CommentConverter::convert).collect(Collectors.toUnmodifiableSet());
    }

    @Transactional
    public void saveCommentIntoBook(Book book, BookComment bookComment, String username) {
        Objects.requireNonNull(book);
        Objects.requireNonNull(bookComment);
        Objects.requireNonNull(username);
        var dbUser = dbUserService.getUserByName(username).orElseThrow(IllegalStateException::new);
        var dbBook = dbBookService.findBookByIsbn(book.isbn()).orElseThrow(IllegalStateException::new);
        var dbComment = new DBBookComment(dbUser, dbBook, bookComment.content());
        bookComment.parentId().map(dbBookCommentService::findById)
                .ifPresentOrElse(parent -> dbComment.setParent(parent.get()),
                        () -> dbComment.setParent(null));
        dbBookCommentService.save(dbComment);
    }
}
