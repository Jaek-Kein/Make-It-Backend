package com.apexrunner.features.challenges.api;

import com.apexrunner.entities.User;
import com.apexrunner.features.challenges.model.ChallengeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/challenges")
@RequiredArgsConstructor
public class ChallengeController {

    private final ChallengeService challengeService;

    @GetMapping
    public ChallengeResponse.ChallengeList listChallenges(@AuthenticationPrincipal User user) {
        return challengeService.listChallenges(user.getId());
    }

    @GetMapping("/{id}")
    public ChallengeResponse.ChallengeItem getChallenge(@AuthenticationPrincipal User user,
                                                        @PathVariable UUID id) {
        return challengeService.getChallenge(user.getId(), id);
    }

    @PostMapping("/{id}/participants")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> joinChallenge(@AuthenticationPrincipal User user,
                                             @PathVariable UUID id) {
        challengeService.joinChallenge(user.getId(), id);
        return Map.of("message", "챌린지에 참가했습니다");
    }

    @DeleteMapping("/{id}/participants/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leaveChallenge(@AuthenticationPrincipal User user,
                               @PathVariable UUID id) {
        challengeService.leaveChallenge(user.getId(), id);
    }

    @GetMapping("/{id}/my-progress")
    public ChallengeResponse.MyProgress getMyProgress(@AuthenticationPrincipal User user,
                                                      @PathVariable UUID id) {
        return challengeService.getMyProgress(user.getId(), id);
    }
}
