package com.apexrunner.features.leaderboard.api;

import com.apexrunner.entities.User;
import com.apexrunner.features.leaderboard.model.LeaderboardResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @GetMapping
    public LeaderboardResponse.Leaderboard getLeaderboard(
            @RequestParam(defaultValue = "all") String period,
            @RequestParam(defaultValue = "50") int limit) {
        return leaderboardService.getLeaderboard(period, limit);
    }

    @GetMapping("/me")
    public LeaderboardResponse.MyRank getMyRank(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "all") String period) {
        return leaderboardService.getMyRank(user.getId(), period);
    }
}
