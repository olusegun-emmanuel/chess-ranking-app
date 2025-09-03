package com.tangent.netstock.assessment.chessrankingapp.service;

import com.tangent.netstock.assessment.chessrankingapp.model.entity.Member;
import java.util.List;

public interface MemberService {
    List<Member> getAllMembers();
    Member addMember(Member member);
    Member updateMember(Long id, Member updated);
    void deleteMember(Long id);
    Member getById(Long id);
    void save(Member member);
    Member getByRank(int rank);
}
