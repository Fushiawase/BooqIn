package fr.uge.booqin.application;

import fr.uge.booqin.component.Collection;
import fr.uge.booqin.converter.CollectionConverter;
import fr.uge.booqin.data.collection.DBCollection;
import fr.uge.booqin.data.collection.DBCollectionService;
import fr.uge.booqin.data.comment.DBCollectionCommentService;
import fr.uge.booqin.data.user.DBUserService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class CollectionService {
    private final DBCollectionService dbCollectionService;
    private final DBCollectionCommentService dbCollectionCommentService;
    private final DBUserService dbUserService;

    public CollectionService(DBCollectionService dbCollectionService, DBUserService dbUserService, DBCollectionCommentService dbCollectionCommentService){
        this.dbCollectionService = Objects.requireNonNull(dbCollectionService);
        this.dbUserService = Objects.requireNonNull(dbUserService);
        this.dbCollectionCommentService = Objects.requireNonNull(dbCollectionCommentService);
    }

    public Optional<Collection> findById(long id){
        return dbCollectionService.findById(id).map(CollectionConverter::convert);
    }

    public Set<Collection> findAllByCreator(String username){
        Objects.requireNonNull(username);
        return dbCollectionService.findAllByCreator(username).stream().map(CollectionConverter::convert).collect(Collectors.toSet());
    }

    public Collection save(Collection collection, String username){
        Objects.requireNonNull(collection);
        Objects.requireNonNull(username);
        var creator = dbUserService.getUserByName(username).orElseThrow();
        var dbCollection = new DBCollection(creator, collection.name(), collection.description(), collection.visible());
        return CollectionConverter.convert(dbCollectionService.save(dbCollection));
    }

    //TODO : On fait 2 accès sur le même objet, autant corriger le code.
    public void deleteByUserAndId(long id, String username){
        var creator = dbUserService.getUserByName(username).orElseThrow();
        if(dbCollectionService.findByIdAndCreator(id, creator).isEmpty()){
            throw new IllegalArgumentException();
        }
        dbCollectionCommentService.deleteByDbCollectionId(id);
        dbCollectionService.deleteById(id);
    }
}
