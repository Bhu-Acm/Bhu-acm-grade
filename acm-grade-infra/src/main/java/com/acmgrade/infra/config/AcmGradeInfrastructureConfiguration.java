package com.acmgrade.infra.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({AcmGradeProperties.class, AcmGradeAuthProperties.class})
public class AcmGradeInfrastructureConfiguration {
}

