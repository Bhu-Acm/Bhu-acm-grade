package com.acmgrade.web.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI acmGradeOpenApi() {
        return new OpenAPI().info(new Info()
                .title("ACM 综合评分系统 API")
                .description("阶段一骨架工程，后续模块会逐步补齐业务实现。")
                .version("0.1.0-SNAPSHOT")
                .contact(new Contact().name("ACM Grade Team"))
                .license(new License().name("Internal Use Only")));
    }
}

