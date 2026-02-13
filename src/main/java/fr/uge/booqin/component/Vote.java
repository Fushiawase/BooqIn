package fr.uge.booqin.component;

import fr.uge.booqin.data.vote.DBVote;

public record Vote(Long id, User voter, String commentIdOrBookId, DBVote.VoteType voteType) {}
