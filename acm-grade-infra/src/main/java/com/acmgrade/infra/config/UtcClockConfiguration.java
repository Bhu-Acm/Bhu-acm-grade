package com.acmgrade.infra.config;

import com.acmgrade.common.constants.TimeZones;
import jakarta.annotation.PostConstruct;
import java.time.Clock;
import java.util.TimeZone;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UtcClockConfiguration {

    @PostConstruct
    void init() {
        TimeZone.setDefault(TimeZone.getTimeZone(TimeZones.UTC));
    }

    @Bean
    public Clock systemClock() {
        return Clock.systemUTC();
    }
}

