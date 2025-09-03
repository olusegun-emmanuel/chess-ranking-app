package com.tangent.netstock.assessment.chessrankingapp.model.dto;

import com.tangent.netstock.assessment.chessrankingapp.utility.MatchOutcome;
import lombok.Data;

@Data
public class MatchResultDTO {
    private Long player1Id;
    private Long player2Id;
    private MatchOutcome outcome;
}
