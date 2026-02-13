package fr.uge.booqin.converter;

import fr.uge.booqin.component.Address;
import fr.uge.booqin.data.address.DBAddress;

import java.util.Objects;

public final class AddressConverter {
    public static DBAddress convert(Address address) {
        Objects.requireNonNull(address);
        return new DBAddress(address.streetName(), address.streetNumber(), address.cityName(), address.postCode());
    }

    public static Address convert(DBAddress address) {
        Objects.requireNonNull(address);
        return new Address(address.getStreetName(), address.getStreetNumber(), address.getCityName(), address.getPostCode());
    }
}
