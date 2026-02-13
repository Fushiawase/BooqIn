package fr.uge.booqin.data.address;

import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class DBAddressService {
    private final DBAddressServiceWithFailure dbAddressServiceWithFailure;

    public DBAddressService(DBAddressServiceWithFailure dbAddressServiceWithFailure) {
        this.dbAddressServiceWithFailure = Objects.requireNonNull(dbAddressServiceWithFailure);
    }

    public void save(DBAddress address) {
        dbAddressServiceWithFailure.save(Objects.requireNonNull(address));
    }
}
