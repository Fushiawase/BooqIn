package fr.uge.booqin.data.lending;

import fr.uge.booqin.data.book.DBBook;
import fr.uge.booqin.data.user.DBUser;
import org.springframework.stereotype.Service;

@Service
public class DBLendingService {
    //TODO mettre en place le systeme de lending avec la queue (ou alors osef et on fera la prochaine fois)

    public void addUserWithBookToQueue(String username, DBBook book) {
        //Mettre dans la queue l'association du User et du Book pour pouvoir le prevenir plus tard que le livre qu'il souhaite est dispo
    }
}
