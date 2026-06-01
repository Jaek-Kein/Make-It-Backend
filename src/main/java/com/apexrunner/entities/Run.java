package com.apexrunner.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "runs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Run {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String name;

    @Column(nullable = false)
    private Instant startedAt;

    @Column(nullable = false)
    private Instant finishedAt;

    @Column(nullable = false)
    private double distanceKm;

    @Column(nullable = false)
    private int durationSeconds;

    private int avgPaceSecondsPerKm;
    private int calories;
    private double elevationGainM;
    private int avgHeartBpm;
    private int cadenceSpm;

    @Builder.Default
    private boolean isPersonalRecord = false;

    private String achievementUnlocked;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
