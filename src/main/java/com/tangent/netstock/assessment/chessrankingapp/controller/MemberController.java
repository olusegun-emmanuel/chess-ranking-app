package com.tangent.netstock.assessment.chessrankingapp.controller;

import com.tangent.netstock.assessment.chessrankingapp.model.entity.Member;
import com.tangent.netstock.assessment.chessrankingapp.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {
    private final MemberService memberService;

    @Operation(summary = "Get all members sorted by rank")
    @GetMapping
    public List<Member> getAllMembers() {
        return memberService.getAllMembers();
    }

    @Operation(summary = "Get a member by ID")
    @GetMapping("/{id}")
    public Member getById(@PathVariable Long id) {
        return memberService.getById(id);
    }

    @Operation(summary = "Create a new member")
    @PostMapping
    public Member addMember(@RequestBody Member member) {
        return memberService.addMember(member);
    }

    @Operation(summary = "Update an existing member by ID")
    @PutMapping("/{id}")
    public Member updateMember(@PathVariable Long id, @RequestBody Member member) {
        return memberService.updateMember(id, member);
    }

    @Operation(summary = "Delete a member by ID")
    @DeleteMapping("/{id}")
    public void deleteMember(@PathVariable Long id) {
        memberService.deleteMember(id);
    }

    @Operation(summary = "Get the leaderboard (ranked members)")
    @GetMapping("/leaderboard")
    public List<Member> getLeaderboard() {
        return memberService.getAllMembers();
    }

}
