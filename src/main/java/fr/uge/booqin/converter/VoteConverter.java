package fr.uge.booqin.converter;

import fr.uge.booqin.component.Vote;
import fr.uge.booqin.data.vote.DBVote;

public class VoteConverter {
    public static Vote convert(DBVote dbVote) {
        String targetString;
        if (dbVote.getVotedBook() != null) {
            targetString = "book:" + dbVote.getVotedBook().getIsbn();
        } else if (dbVote.getVotedBookComment() != null) {
            targetString = "bookcomment:" + dbVote.getVotedBookComment().getId();
        } else if (dbVote.getVotedCollectionComment() != null) {
            targetString = "collectioncomment:" + dbVote.getVotedCollectionComment().getId();
        } else {
            throw new IllegalStateException("DBVote has no target?!");
        }

        return new Vote(
                dbVote.getId(),
                UserConverter.convert(dbVote.getVoter()),
                targetString,
                dbVote.getVoteType()
        );
    }
}
