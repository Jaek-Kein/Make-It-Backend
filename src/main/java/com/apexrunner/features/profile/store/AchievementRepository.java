package com.apexrunner.features.profile.store;

import com.apexrunner.entities.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AchievementRepository extends JpaRepository<Achievement, Long> {
    List<Achievement> findAllByUserId(UUID userId);
    Optional<Achievement> findByUserIdAndAchievementId(UUID userId, String achievementId);
    boolean existsByUserIdAndAchievementId(UUID userId, String achievementId);
}
