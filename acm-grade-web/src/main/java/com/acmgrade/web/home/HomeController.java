package com.acmgrade.web.home;

import com.acmgrade.common.model.ModuleName;
import com.acmgrade.infra.config.AcmGradeProperties;
import java.time.Clock;
import java.time.Instant;
import java.util.Arrays;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final Clock clock;
    private final AcmGradeProperties properties;

    public HomeController(Clock clock, AcmGradeProperties properties) {
        this.clock = clock;
        this.properties = properties;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("viewModel", new HomeViewModel(
                "ACM 综合评分系统",
                "Java 21 + Spring Boot 3.x 多模块单体骨架已初始化，后续阶段将在此基础上逐步填充业务能力。",
                Arrays.asList(ModuleName.values()),
                Instant.now(clock),
                properties.getDisplayZone(),
                System.getProperty("java.version")));
        return "index";
    }
}

