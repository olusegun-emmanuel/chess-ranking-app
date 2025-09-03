package com.tangent.netstock.assessment.chessrankingapp.service;

import com.tangent.netstock.assessment.chessrankingapp.model.dto.MatchResultDTO;

public interface MatchService {
    void recordMatch(MatchResultDTO match);
}
