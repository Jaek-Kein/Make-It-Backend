package com.apexrunner.features.clubs.api;

import com.apexrunner.entities.Club;
import com.apexrunner.entities.User;
import com.apexrunner.features.auth.store.UserRepository;
import com.apexrunner.features.clubs.model.ClubResponse;
import com.apexrunner.features.clubs.store.ClubRepository;
import com.apexrunner.shared.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClubService {

    private final ClubRepository clubRepository;
    private final UserRepository userRepository;

    public ClubResponse.ClubList listClubs(UUID userId) {
        User me = findUser(userId);
        List<Club> clubs = clubRepository.findAll();

        List<ClubResponse.ClubItem> items = clubs.stream()
                .map(c -> new ClubResponse.ClubItem(
                        c.getId(), c.getName(), c.getMemberCount(), c.getBadge(),
                        me.getClub() != null && me.getClub().getId().equals(c.getId())))
                .toList();

        return new ClubResponse.ClubList(items);
    }

    public ClubResponse.ClubDetail getClub(UUID userId, UUID clubId) {
        Club club = findClub(clubId);
        List<User> members = userRepository.findAllByClubId(clubId);
        List<ClubResponse.MemberItem> memberItems = members.stream()
                .map(u -> new ClubResponse.MemberItem(u.getId(), u.getName(), u.getAvatarUrl()))
                .toList();
        return new ClubResponse.ClubDetail(club.getId(), club.getName(), club.getMemberCount(), club.getBadge(), memberItems);
    }

    @Transactional
    public void joinClub(UUID userId, UUID clubId) {
        User user = findUser(userId);
        Club club = findClub(clubId);

        if (user.getClub() != null && user.getClub().getId().equals(clubId)) {
            throw ApiException.conflict("CLUB_ALREADY_MEMBER", "이미 가입된 클럽입니다");
        }
        if (user.getClub() != null) {
            Club previousClub = user.getClub();
            previousClub.setMemberCount(Math.max(0, previousClub.getMemberCount() - 1));
            clubRepository.save(previousClub);
        }

        user.setClub(club);
        club.setMemberCount(club.getMemberCount() + 1);
        userRepository.save(user);
        clubRepository.save(club);
    }

    @Transactional
    public void leaveClub(UUID userId, UUID clubId) {
        User user = findUser(userId);
        Club club = findClub(clubId);

        if (user.getClub() == null || !user.getClub().getId().equals(clubId)) {
            throw ApiException.badRequest("CLUB_NOT_MEMBER", "해당 클럽의 멤버가 아닙니다");
        }

        user.setClub(null);
        club.setMemberCount(Math.max(0, club.getMemberCount() - 1));
        userRepository.save(user);
        clubRepository.save(club);
    }

    private Club findClub(UUID clubId) {
        return clubRepository.findById(clubId)
                .orElseThrow(() -> ApiException.notFound("CLUB_NOT_FOUND", "클럽을 찾을 수 없습니다"));
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "사용자를 찾을 수 없습니다"));
    }
}
