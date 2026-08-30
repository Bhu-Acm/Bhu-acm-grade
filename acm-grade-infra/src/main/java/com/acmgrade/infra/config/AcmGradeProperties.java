package com.acmgrade.infra.config;

import com.acmgrade.common.constants.TimeZones;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "acm-grade")
public class AcmGradeProperties {

    private String displayZone = TimeZones.ASIA_SHANGHAI;
    private final Frontend frontend = new Frontend();
    private final PlatformApi platformApi = new PlatformApi();
    private final Jwt jwt = new Jwt();

    @Getter
    @Setter
    public static class Frontend {

        private String allowedOrigins = "http://localhost:5173,http://127.0.0.1:5173";
    }

    @Getter
    @Setter
    public static class PlatformApi {

        private String codeforcesBaseUrl = "https://codeforces.com/api";
        private String nowcoderBaseUrl = "https://dapi.nowcoder.com/v1";
        private String nowcoderApiKey;
        private String nowcoderBearerToken;
        private int timeoutMs = 5000;
        private int rateLimit = 5;
    }

    @Getter
    @Setter
    public static class Jwt {

        private String accessSecret = "change-me-access-secret";
        private String refreshSecret = "change-me-refresh-secret";
        private long accessExpiresIn = 3600L;
        private long refreshExpiresIn = 604800L;
    }
}
