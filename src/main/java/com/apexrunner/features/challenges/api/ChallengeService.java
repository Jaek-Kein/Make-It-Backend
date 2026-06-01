package com.apexrunner.features.challenges.api;

import com.apexrunner.entities.Challenge;
import com.apexrunner.entities.ChallengeParticipant;
import com.apexrunner.entities.User;
import com.apexrunner.features.auth.store.UserRepository;
import com.apexrunner.features.challenges.model.ChallengeResponse;
import com.apexrunner.features.challenges.store.ChallengeParticipantRepository;
import com.apexrunner.features.challenges.store.ChallengeRepository;
import com.apexrunner.shared.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChallengeService {

    private final ChallengeRepository challengeRepository;
    private final ChallengeParticipantRepository participantRepository;
    private final UserRepository userRepository;

    public ChallengeResponse.ChallengeList listChallenges(UUID userId) {
        List<Challenge> challenges = challengeRepository.findAllActive(Instant.now());

        List<ChallengeResponse.ChallengeItem> items = challenges.stream()
                .map(c -> {
                    boolean isJoined = participantRepository.existsByChallengeIdAndUserId(c.getId(), userId);
                    double currentValue = 0;
                    if (isJoined) {
                        currentValue = participantRepository
                                .findByChallengeIdAndUserId(c.getId(), userId)
                                .map(ChallengeParticipant::getCurrentValue)
                                .orElse(0.0);
                    }
                    int daysLeft = (int) ChronoUnit.DAYS.between(Instant.now(), c.getEndsAt());
                    ChallengeResponse.ProgressSummary progress = isJoined
                            ? new ChallengeResponse.ProgressSummary(currentValue, c.getTargetValue())
                            : null;
                    return new ChallengeResponse.ChallengeItem(
                            c.getId(), c.getTitle(), c.getDescription(),
                            c.getType(), c.getTargetValue(), c.getUnit(),
                            c.getParticipantCount(), Math.max(0, daysLeft),
                            c.getBadge(), isJoined, progress);
                }).toList();

        return new ChallengeResponse.ChallengeList(items);
    }

    public ChallengeResponse.ChallengeItem getChallenge(UUID userId, UUID challengeId) {
        Challenge c = findChallenge(challengeId);
        boolean isJoined = participantRepository.existsByChallengeIdAndUserId(challengeId, userId);
        double currentValue = isJoined
                ? participantRepository.findByChallengeIdAndUserId(challengeId, userId)
                        .map(ChallengeParticipant::getCurrentValue).orElse(0.0)
                : 0;
        int daysLeft = (int) ChronoUnit.DAYS.between(Instant.now(), c.getEndsAt());
        ChallengeResponse.ProgressSummary progress = isJoined
                ? new ChallengeResponse.ProgressSummary(currentValue, c.getTargetValue())
                : null;
        return new ChallengeResponse.ChallengeItem(
                c.getId(), c.getTitle(), c.getDescription(),
                c.getType(), c.getTargetValue(), c.getUnit(),
                c.getParticipantCount(), Math.max(0, daysLeft),
                c.getBadge(), isJoined, progress);
    }

    @Transactional
    public void joinChallenge(UUID userId, UUID challengeId) {
        if (participantRepository.existsByChallengeIdAndUserId(challengeId, userId)) {
            throw ApiException.conflict("CHALLENGE_ALREADY_JOINED", "이미 참가 중인 챌린지입니다");
        }
        Challenge challenge = findChallenge(challengeId);
        User user = findUser(userId);

        ChallengeParticipant participant = ChallengeParticipant.builder()
                .challenge(challenge)
                .user(user)
                .build();
        participantRepository.save(participant);

        challenge.setParticipantCount(challenge.getParticipantCount() + 1);
        challengeRepository.save(challenge);
    }

    @Transactional
    public void leaveChallenge(UUID userId, UUID challengeId) {
        ChallengeParticipant participant = participantRepository
                .findByChallengeIdAndUserId(challengeId, userId)
                .orElseThrow(() -> ApiException.badRequest("CHALLENGE_NOT_JOINED", "참가하지 않은 챌린지입니다"));

        participantRepository.delete(participant);

        Challenge challenge = findChallenge(challengeId);
        challenge.setParticipantCount(Math.max(0, challenge.getParticipantCount() - 1));
        challengeRepository.save(challenge);
    }

    public ChallengeResponse.MyProgress getMyProgress(UUID userId, UUID challengeId) {
        findChallenge(challengeId);
        ChallengeParticipant participant = participantRepository
                .findByChallengeIdAndUserId(challengeId, userId)
                .orElseThrow(() -> ApiException.badRequest("CHALLENGE_NOT_JOINED", "참가하지 않은 챌린지입니다"));

        Challenge challenge = participant.getChallenge();
        double pct = challenge.getTargetValue() > 0
                ? Math.min(100, participant.getCurrentValue() / challenge.getTargetValue() * 100)
                : 0;
        return new ChallengeResponse.MyProgress(
                participant.getCurrentValue(), challenge.getTargetValue(), Math.round(pct * 10.0) / 10.0);
    }

    private Challenge findChallenge(UUID challengeId) {
        return challengeRepository.findById(challengeId)
                .orElseThrow(() -> ApiException.notFound("CHALLENGE_NOT_FOUND", "챌린지를 찾을 수 없습니다"));
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "사용자를 찾을 수 없습니다"));
    }
}
