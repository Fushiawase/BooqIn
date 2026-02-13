package fr.uge.booqin.converter;

import fr.uge.booqin.component.Collection;
import fr.uge.booqin.data.collection.DBCollection;

import java.util.Objects;

public final class CollectionConverter {
    public static Collection convert(DBCollection dbCollection){
        Objects.requireNonNull(dbCollection);
        return new Collection(dbCollection.getId(),
                dbCollection.getName(),
                dbCollection.getDescription(),
                UserConverter.convert(dbCollection.getCreator()),
                dbCollection.getVisible());
    }

    public static DBCollection convert(Collection collection){
        Objects.requireNonNull(collection);
        return new DBCollection(UserConverter.convert(collection.user()),
                collection.name(),
                collection.description(),
                collection.visible());
    }
}
