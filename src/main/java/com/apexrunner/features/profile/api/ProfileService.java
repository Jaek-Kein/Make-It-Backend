package com.apexrunner.features.profile.api;

import com.apexrunner.entities.Achievement;
import com.apexrunner.entities.Run;
import com.apexrunner.entities.User;
import com.apexrunner.features.auth.store.UserRepository;
import com.apexrunner.features.profile.model.ProfileRequest;
import com.apexrunner.features.profile.model.ProfileResponse;
import com.apexrunner.features.profile.store.AchievementRepository;
import com.apexrunner.features.profile.store.RunRepository;
import com.apexrunner.shared.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;
    private final AchievementRepository achievementRepository;
    private final RunRepository runRepository;

    @Value("${app.cdn.base-url}")
    private String cdnBaseUrl;

    // 업적 정의 (실제 운영에서는 DB 또는 설정 파일로 관리)
    private static final List<Map<String, String>> ALL_ACHIEVEMENTS = List.of(
        Map.of("id", "first_10k",    "label", "첫 10K",      "icon", "trophy"),
        Map.of("id", "streak_7",     "label", "7일 스트릭",   "icon", "fire"),
        Map.of("id", "sub20_5k",     "label", "5K 20분 내",  "icon", "timer"),
        Map.of("id", "mountain_king","label", "산악왕",        "icon", "mountain")
    );

    public ProfileResponse.Me getMe(UUID userId) {
        User user = findUser(userId);
        ProfileResponse.ClubSummary clubSummary = user.getClub() == null ? null
                : new ProfileResponse.ClubSummary(user.getClub().getId(), user.getClub().getName());
        return new ProfileResponse.Me(
                user.getId(), user.getName(), user.getAvatarUrl(),
                user.getTotalKm(), user.getAvgPaceSecondsPerKm(),
                user.getStreakDays(), user.getTotalRuns(), clubSummary);
    }

    @Transactional
    public ProfileResponse.Me updateMe(UUID userId, ProfileRequest.UpdateMe request) {
        User user = findUser(userId);
        if (request.name() != null) user.setName(request.name());
        userRepository.save(user);
        return getMe(userId);
    }

    @Transactional
    public Map<String, String> uploadAvatar(UUID userId, MultipartFile file) {
        if (file.isEmpty()) {
            throw ApiException.badRequest("PROFILE_EMPTY_FILE", "파일이 비어 있습니다");
        }
        String ext = getExtension(file.getOriginalFilename());
        String filename = "avatars/" + userId + "." + ext;
        try {
            Path uploadPath = Paths.get("uploads", filename);
            Files.createDirectories(uploadPath.getParent());
            file.transferTo(uploadPath.toFile());
        } catch (IOException e) {
            throw ApiException.badRequest("PROFILE_UPLOAD_FAILED", "파일 업로드에 실패했습니다");
        }
        String avatarUrl = cdnBaseUrl + "/" + filename;
        User user = findUser(userId);
        user.setAvatarUrl(avatarUrl);
        userRepository.save(user);
        return Map.of("avatarUrl", avatarUrl);
    }

    @Transactional
    public void deleteAvatar(UUID userId) {
        User user = findUser(userId);
        user.setAvatarUrl(null);
        userRepository.save(user);
    }

    public ProfileResponse.Achievements getAchievements(UUID userId) {
        List<Achievement> unlocked = achievementRepository.findAllByUserId(userId);
        List<ProfileResponse.AchievementItem> items = ALL_ACHIEVEMENTS.stream()
                .map(def -> {
                    Achievement match = unlocked.stream()
                            .filter(a -> a.getAchievementId().equals(def.get("id")))
                            .findFirst().orElse(null);
                    return new ProfileResponse.AchievementItem(
                            def.get("id"), def.get("label"), def.get("icon"),
                            match != null, match != null ? match.getUnlockedAt() : null);
                }).toList();
        return new ProfileResponse.Achievements(items);
    }

    public ProfileResponse.PersonalRecords getPersonalRecords(UUID userId) {
        List<ProfileResponse.PersonalRecordItem> records = List.of(
                buildRecord(userId, "5K",   5.0,  10.0),
                buildRecord(userId, "10K",  10.0, 21.0),
                buildRecord(userId, "half", 21.0, 42.0),
                buildRecord(userId, "full", 42.0, 999.0)
        );
        return new ProfileResponse.PersonalRecords(records);
    }

    private ProfileResponse.PersonalRecordItem buildRecord(UUID userId, String label, double minKm, double maxKm) {
        return runRepository.findPersonalBest(userId, minKm, maxKm)
                .map(run -> new ProfileResponse.PersonalRecordItem(
                        label, run.getDurationSeconds(), run.getAvgPaceSecondsPerKm(),
                        run.getStartedAt(), run.getId()))
                .orElse(new ProfileResponse.PersonalRecordItem(label, null, null, null, null));
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "사용자를 찾을 수 없습니다"));
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) return "jpg";
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }
}
