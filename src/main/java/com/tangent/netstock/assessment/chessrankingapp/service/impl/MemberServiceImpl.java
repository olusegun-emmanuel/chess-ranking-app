package com.tangent.netstock.assessment.chessrankingapp.service.impl;

import com.tangent.netstock.assessment.chessrankingapp.model.entity.Member;
import com.tangent.netstock.assessment.chessrankingapp.repository.MemberRepository;
import com.tangent.netstock.assessment.chessrankingapp.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {

    private final MemberRepository repository;

    @Override
    public List<Member> getAllMembers() {
        return repository.findAll().stream()
                .sorted(Comparator.comparingInt(Member::getRank))
                .toList();
    }

    @Override
    public Member addMember(Member member) {
        int maxRank = repository.findAll().stream()
                .mapToInt(Member::getRank)
                .max()
                .orElse(0);
        member.setRank(maxRank + 1);
        return repository.save(member);
    }

    @Override
    public Member updateMember(Long id, Member updated) {
        Member existing = repository.findById(id).orElseThrow();
        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setEmail(updated.getEmail());
        existing.setBirthday(updated.getBirthday());
        existing.setGamesPlayed(updated.getGamesPlayed());
        return repository.save(existing);
    }

    @Override
    public void deleteMember(Long id) {
        repository.deleteById(id);
    }

    @Override
    public Member getById(Long id) {
        return repository.findById(id).orElseThrow();
    }

    @Override
    public void save(Member member) {
        repository.save(member);
    }

    @Override
    public Member getByRank(int rank) {
        return repository.findByRank(rank).orElse(null);
    }
}
