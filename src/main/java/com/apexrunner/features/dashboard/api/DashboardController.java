package com.apexrunner.features.dashboard.api;

import com.apexrunner.entities.User;
import com.apexrunner.features.dashboard.model.DashboardResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    public DashboardResponse.Stats getStats(@AuthenticationPrincipal User user) {
        return dashboardService.getStats(user.getId());
    }

    @GetMapping("/recent-activities")
    public DashboardResponse.RecentActivities getRecentActivities(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "5") int limit) {
        return dashboardService.getRecentActivities(user.getId(), limit);
    }
}
