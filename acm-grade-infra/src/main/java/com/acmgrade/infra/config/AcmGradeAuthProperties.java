package com.acmgrade.infra.config;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "acm-grade.auth")
public class AcmGradeAuthProperties {

    private List<DemoAccount> demoAccounts = new ArrayList<>();

    @Getter
    @Setter
    public static class DemoAccount {

        private String userId;
        private String username;
        private String password;
        private String displayName;
        private List<String> roles = new ArrayList<>();
        private boolean enabled = true;
    }
}
