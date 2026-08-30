package com.acmgrade.web.health;

import com.acmgrade.common.api.ApiResponse;
import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
public class HealthPingController {

    private final Clock clock;

    public HealthPingController(Clock clock) {
        this.clock = clock;
    }

    @GetMapping("/ping")
    public ApiResponse<Map<String, Object>> ping() {
        return ApiResponse.success(Map.of(
                "status", "UP",
                "service", "acm-grade-web",
                "timestamp", Instant.now(clock)));
    }
}
