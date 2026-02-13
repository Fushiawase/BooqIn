package fr.uge.booqin.converter;

import fr.uge.booqin.component.BookComment;
import fr.uge.booqin.component.CollectionComment;
import fr.uge.booqin.data.comment.DBBookComment;
import fr.uge.booqin.data.comment.DBCollectionComment;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public final class CommentConverter {
    public static CollectionComment convert(DBCollectionComment dbCollectionComment) {
        Objects.requireNonNull(dbCollectionComment);
        return  new CollectionComment(dbCollectionComment.getId(),
                UserConverter.convert(dbCollectionComment.getCommenter()),
                dbCollectionComment.getDbCollection().getId(),
                dbCollectionComment.getContent(),
                dbCollectionComment.getCreationDate(),
                dbCollectionComment.getReplies().stream().map(CommentConverter::convert).collect(Collectors.toUnmodifiableSet()),
                Optional.ofNullable(dbCollectionComment.getParent()).map(DBCollectionComment::getId));
    }

    public static BookComment convert(DBBookComment dbBookComment) {
        Objects.requireNonNull(dbBookComment);
        return  new BookComment(dbBookComment.getId(),
                UserConverter.convert(dbBookComment.getCommenter()),
                dbBookComment.getDbBook().getIsbn(),
                dbBookComment.getContent(),
                dbBookComment.getCreationDate(),
                dbBookComment.getReplies().stream().map(CommentConverter::convert).collect(Collectors.toUnmodifiableSet()),
                Optional.ofNullable(dbBookComment.getParent()).map(DBBookComment::getId));
    }
}