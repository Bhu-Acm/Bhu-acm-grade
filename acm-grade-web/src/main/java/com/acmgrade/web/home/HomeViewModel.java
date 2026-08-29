package com.acmgrade.web.home;

import com.acmgrade.common.model.ModuleName;
import java.time.Instant;
import java.util.List;

public record HomeViewModel(
        String title,
        String description,
        List<ModuleName> modules,
        Instant generatedAt,
        String displayZone,
        String javaVersion) {
}

