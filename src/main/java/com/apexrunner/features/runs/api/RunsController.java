package com.apexrunner.features.runs.api;

import com.apexrunner.entities.User;
import com.apexrunner.features.runs.model.RunRequest;
import com.apexrunner.features.runs.model.RunResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/runs")
@RequiredArgsConstructor
public class RunsController {

    private final RunsService runsService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RunResponse.CreateRun createRun(@AuthenticationPrincipal User user,
                                           @Valid @RequestBody RunRequest.CreateRun request) {
        return runsService.createRun(user.getId(), request);
    }

    @GetMapping
    public RunResponse.RunList listRuns(@AuthenticationPrincipal User user,
                                        @RequestParam(required = false) String after,
                                        @RequestParam(defaultValue = "20") int limit) {
        return runsService.listRuns(user.getId(), after, limit);
    }

    @GetMapping("/{id}")
    public RunResponse.RunDetail getRun(@AuthenticationPrincipal User user,
                                        @PathVariable UUID id) {
        return runsService.getRun(user.getId(), id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRun(@AuthenticationPrincipal User user,
                          @PathVariable UUID id) {
        runsService.deleteRun(user.getId(), id);
    }

    @PostMapping("/{id}/route")
    @ResponseStatus(HttpStatus.CREATED)
    public RunResponse.SaveRoute saveRoute(@AuthenticationPrincipal User user,
                                           @PathVariable UUID id,
                                           @Valid @RequestBody RunRequest.SaveRoute request) {
        return runsService.saveRoute(user.getId(), id, request);
    }

    @GetMapping("/{id}/route")
    public RunResponse.RouteDetail getRoute(@AuthenticationPrincipal User user,
                                            @PathVariable UUID id) {
        return runsService.getRoute(user.getId(), id);
    }
}
