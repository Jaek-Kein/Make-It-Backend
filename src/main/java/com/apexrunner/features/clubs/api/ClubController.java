package com.apexrunner.features.clubs.api;

import com.apexrunner.entities.User;
import com.apexrunner.features.clubs.model.ClubResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/clubs")
@RequiredArgsConstructor
public class ClubController {

    private final ClubService clubService;

    @GetMapping
    public ClubResponse.ClubList listClubs(@AuthenticationPrincipal User user) {
        return clubService.listClubs(user.getId());
    }

    @GetMapping("/{id}")
    public ClubResponse.ClubDetail getClub(@AuthenticationPrincipal User user,
                                           @PathVariable UUID id) {
        return clubService.getClub(user.getId(), id);
    }

    @PostMapping("/{id}/members")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> joinClub(@AuthenticationPrincipal User user,
                                        @PathVariable UUID id) {
        clubService.joinClub(user.getId(), id);
        return Map.of("message", "클럽에 가입했습니다");
    }

    @DeleteMapping("/{id}/members/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leaveClub(@AuthenticationPrincipal User user,
                          @PathVariable UUID id) {
        clubService.leaveClub(user.getId(), id);
    }
}
