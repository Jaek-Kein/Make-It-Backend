package com.apexrunner.entities;

import jakarta.persistence.*;
import lombok.*;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.LineString;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "run_routes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RunRoute {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "run_id", nullable = false)
    private Run run;

    // SRID 4326 (WGS84) LINESTRINGZM — Z=고도, M=유닉스타임스탬프
    @Column(nullable = false, columnDefinition = "geometry(LinestringZM,4326)")
    private LineString route;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
