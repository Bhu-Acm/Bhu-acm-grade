package com.acmgrade.web.health;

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
    public Map<String, Object> ping() {
        return Map.of(
                "status", "UP",
                "service", "acm-grade-web",
                "timestamp", Instant.now(clock));
    }
}

