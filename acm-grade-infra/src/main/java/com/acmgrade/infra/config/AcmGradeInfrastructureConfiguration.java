package com.acmgrade.infra.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({AcmGradeProperties.class, AcmGradeAuthProperties.class})
@EntityScan(basePackages = "com.acmgrade.infra.persistence.entity")
@EnableJpaRepositories(basePackages = "com.acmgrade.infra.persistence.repository")
public class AcmGradeInfrastructureConfiguration {
}
