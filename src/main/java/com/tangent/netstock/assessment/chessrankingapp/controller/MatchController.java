package com.tangent.netstock.assessment.chessrankingapp.controller;

import com.tangent.netstock.assessment.chessrankingapp.model.dto.MatchResultDTO;
import com.tangent.netstock.assessment.chessrankingapp.service.MatchService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;

    @Operation(summary = "Record a match result and update rankings")
    @PostMapping
    public void recordMatch(@RequestBody MatchResultDTO matchResultDTO) {
        matchService.recordMatch(matchResultDTO);
    }
}
