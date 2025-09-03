package com.tangent.netstock.assessment.chessrankingapp.service.impl;

import com.tangent.netstock.assessment.chessrankingapp.model.dto.MatchResultDTO;
import com.tangent.netstock.assessment.chessrankingapp.model.entity.Member;
import com.tangent.netstock.assessment.chessrankingapp.service.MatchService;
import com.tangent.netstock.assessment.chessrankingapp.service.MemberService;
import com.tangent.netstock.assessment.chessrankingapp.utility.MatchOutcome;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.function.BiConsumer;


@Service
@RequiredArgsConstructor
public class MatchServiceImpl implements MatchService {

    private final MemberService memberService;

    @Override
    @Transactional
    public void recordMatch(MatchResultDTO matchResult) {
        Member player1 = memberService.getById(matchResult.getPlayer1Id());
        Member player2 = memberService.getById(matchResult.getPlayer2Id());

        Member higher = (player1.getRank() <= player2.getRank()) ? player1 : player2;
        Member lower  = (higher == player1) ? player2 : player1;

        MatchOutcome outcome = matchResult.getOutcome();
        getRankingStrategy(outcome).accept(higher, lower);

        incrementGamesPlayed(higher, lower);

        memberService.save(higher);
        memberService.save(lower);
    }


    private BiConsumer<Member, Member> getRankingStrategy(MatchOutcome outcome) {
        return switch (outcome) {
            case PLAYER1_WIN -> this::handleHigherRankedWin;
            case PLAYER2_WIN -> this::handleLowerRankedWin;
            case DRAW -> this::handleDraw;
        };
    }


    private void handleHigherRankedWin(Member higher, Member lower) {
        // No changes rank hence do nothin
        // just a demonstration
    }


    private void handleDraw(Member higher, Member lower) {
        int gap = lower.getRank() - higher.getRank();
        if (gap > 1) {
            shiftRank(lower, lower.getRank() - 1);
        }
    }

    private void handleLowerRankedWin(Member higher, Member lower) {
        int gap = lower.getRank() - higher.getRank();
        shiftRank(higher, higher.getRank() + 1);
        shiftRank(lower, lower.getRank() - (gap / 2));
    }

    /**
     * Adjusts a member’s rank, swapping with any member currently at that rank.
     */
    private void shiftRank(Member member, int newRank) {
        if (newRank == member.getRank()) return;

        Member occupyingMember = memberService.getByRank(newRank);
        if (occupyingMember != null) {
            occupyingMember.setRank(member.getRank());
            memberService.save(occupyingMember);
        }
        member.setRank(newRank);
    }

    /**
     * Increments games played for both members.
     */
    private void incrementGamesPlayed(Member... members) {
        for (Member m : members) {
            m.setGamesPlayed(m.getGamesPlayed() + 1);
        }
    }

}
