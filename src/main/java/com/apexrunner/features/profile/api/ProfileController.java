package com.apexrunner.features.profile.api;

import com.apexrunner.entities.User;
import com.apexrunner.features.profile.model.ProfileRequest;
import com.apexrunner.features.profile.model.ProfileResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping("/me")
    public ProfileResponse.Me getMe(@AuthenticationPrincipal User user) {
        return profileService.getMe(user.getId());
    }

    @PatchMapping("/me")
    public ProfileResponse.Me updateMe(@AuthenticationPrincipal User user,
                                       @Valid @RequestBody ProfileRequest.UpdateMe request) {
        return profileService.updateMe(user.getId(), request);
    }

    @PutMapping(value = "/me/avatar", consumes = "multipart/form-data")
    public Map<String, String> uploadAvatar(@AuthenticationPrincipal User user,
                                            @RequestParam("file") MultipartFile file) {
        return profileService.uploadAvatar(user.getId(), file);
    }

    @DeleteMapping("/me/avatar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAvatar(@AuthenticationPrincipal User user) {
        profileService.deleteAvatar(user.getId());
    }

    @GetMapping("/me/achievements")
    public ProfileResponse.Achievements getAchievements(@AuthenticationPrincipal User user) {
        return profileService.getAchievements(user.getId());
    }

    @GetMapping("/me/personal-records")
    public ProfileResponse.PersonalRecords getPersonalRecords(@AuthenticationPrincipal User user) {
        return profileService.getPersonalRecords(user.getId());
    }
}
