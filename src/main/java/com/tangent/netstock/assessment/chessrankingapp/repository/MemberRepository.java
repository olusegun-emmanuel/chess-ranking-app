package com.tangent.netstock.assessment.chessrankingapp.repository;

import com.tangent.netstock.assessment.chessrankingapp.model.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByRank(int rank);
}

