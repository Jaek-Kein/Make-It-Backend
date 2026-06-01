package com.apexrunner.features.runs.api;

import com.apexrunner.entities.Run;
import com.apexrunner.entities.RunRoute;
import com.apexrunner.entities.User;
import com.apexrunner.features.auth.store.UserRepository;
import com.apexrunner.features.runs.model.RunRequest;
import com.apexrunner.features.runs.model.RunResponse;
import com.apexrunner.features.runs.store.RunRouteRepository;
import com.apexrunner.features.runs.store.RunsRepository;
import com.apexrunner.shared.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RunsService {

    private static final int SRID_WGS84 = 4326;
    private static final int DEFAULT_LIMIT = 20;

    private final RunsRepository runsRepository;
    private final RunRouteRepository runRouteRepository;
    private final UserRepository userRepository;
    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), SRID_WGS84);

    @Transactional
    public RunResponse.CreateRun createRun(UUID userId, RunRequest.CreateRun request) {
        User user = findUser(userId);
        Run run = Run.builder()
                .user(user)
                .startedAt(request.startedAt())
                .finishedAt(request.finishedAt())
                .distanceKm(request.distanceKm())
                .durationSeconds(request.durationSeconds())
                .avgPaceSecondsPerKm(request.avgPaceSecondsPerKm())
                .calories(request.calories())
                .elevationGainM(request.elevationGainM())
                .avgHeartBpm(request.avgHeartBpm())
                .cadenceSpm(request.cadenceSpm())
                .isPersonalRecord(request.isPersonalRecord())
                .achievementUnlocked(request.achievementUnlocked())
                .build();
        runsRepository.save(run);

        // 유저 통계 갱신
        user.setTotalRuns(user.getTotalRuns() + 1);
        user.setTotalKm(user.getTotalKm() + request.distanceKm());
        if (request.avgPaceSecondsPerKm() > 0) {
            int newAvg = (int) ((user.getAvgPaceSecondsPerKm() * (user.getTotalRuns() - 1)
                    + request.avgPaceSecondsPerKm()) / user.getTotalRuns());
            user.setAvgPaceSecondsPerKm(newAvg);
        }
        userRepository.save(user);

        return new RunResponse.CreateRun(run.getId(), run.isPersonalRecord());
    }

    public RunResponse.RunList listRuns(UUID userId, String afterCursor, int limit) {
        UUID afterId = afterCursor != null ? UUID.fromString(afterCursor) : null;
        int pageSize = Math.min(limit > 0 ? limit : DEFAULT_LIMIT, 100);

        List<Run> runs = runsRepository.findPageByUserId(userId, afterId, pageSize + 1);
        boolean hasNext = runs.size() > pageSize;
        List<Run> page = hasNext ? runs.subList(0, pageSize) : runs;

        List<RunResponse.RunSummary> summaries = page.stream()
                .map(r -> new RunResponse.RunSummary(
                        r.getId(), r.getName(), r.getStartedAt(),
                        r.getDistanceKm(), r.getAvgPaceSecondsPerKm(), r.getCalories()))
                .toList();

        String nextCursor = hasNext ? page.get(page.size() - 1).getId().toString() : null;
        return new RunResponse.RunList(summaries, nextCursor);
    }

    public RunResponse.RunDetail getRun(UUID userId, UUID runId) {
        Run run = findRun(userId, runId);
        return toDetail(run);
    }

    @Transactional
    public void deleteRun(UUID userId, UUID runId) {
        Run run = findRun(userId, runId);
        runsRepository.delete(run);

        User user = run.getUser();
        user.setTotalRuns(Math.max(0, user.getTotalRuns() - 1));
        user.setTotalKm(Math.max(0, user.getTotalKm() - run.getDistanceKm()));
        userRepository.save(user);
    }

    @Transactional
    public RunResponse.SaveRoute saveRoute(UUID userId, UUID runId, RunRequest.SaveRoute request) {
        Run run = findRun(userId, runId);

        if (runRouteRepository.existsByRunId(runId)) {
            throw ApiException.conflict("ROUTE_ALREADY_EXISTS", "이미 경로가 저장된 러닝입니다");
        }

        List<RunRequest.GpsPoint> points = request.points();
        Coordinate[] coordinates = points.stream()
                .map(p -> new CoordinateXYZM(p.lng(), p.lat(), p.altM(), p.timestamp().getEpochSecond()))
                .toArray(Coordinate[]::new);

        LineString lineString = geometryFactory.createLineString(coordinates);
        lineString.setSRID(SRID_WGS84);

        RunRoute route = RunRoute.builder()
                .run(run)
                .route(lineString)
                .build();
        runRouteRepository.save(route);

        return new RunResponse.SaveRoute(points.size(), run.getDistanceKm());
    }

    public RunResponse.RouteDetail getRoute(UUID userId, UUID runId) {
        findRun(userId, runId);

        RunRoute routeEntity = runRouteRepository.findByRunId(runId)
                .orElseThrow(() -> ApiException.notFound("ROUTE_NOT_FOUND", "저장된 경로가 없습니다"));

        LineString lineString = routeEntity.getRoute();
        List<RunResponse.RoutePoint> points = Arrays.stream(lineString.getCoordinates())
                .map(c -> new RunResponse.RoutePoint(c.getY(), c.getX(), c.getZ(),
                        java.time.Instant.ofEpochSecond((long) c.getM())))
                .toList();

        Envelope env = lineString.getEnvelopeInternal();
        RunResponse.BoundingBox bbox = new RunResponse.BoundingBox(
                env.getMinY(), env.getMinX(), env.getMaxY(), env.getMaxX());

        return new RunResponse.RouteDetail(runId, points, bbox);
    }

    private Run findRun(UUID userId, UUID runId) {
        Run run = runsRepository.findById(runId)
                .orElseThrow(() -> ApiException.notFound("RUN_NOT_FOUND", "러닝 기록을 찾을 수 없습니다"));
        if (!run.getUser().getId().equals(userId)) {
            throw ApiException.forbidden("RUN_ACCESS_DENIED", "접근 권한이 없습니다");
        }
        return run;
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("USER_NOT_FOUND", "사용자를 찾을 수 없습니다"));
    }

    private RunResponse.RunDetail toDetail(Run run) {
        return new RunResponse.RunDetail(
                run.getId(), run.getName(), run.getStartedAt(), run.getFinishedAt(),
                run.getDistanceKm(), run.getDurationSeconds(), run.getAvgPaceSecondsPerKm(),
                run.getCalories(), run.getElevationGainM(), run.getAvgHeartBpm(),
                run.getCadenceSpm(), run.isPersonalRecord(), run.getAchievementUnlocked());
    }
}
