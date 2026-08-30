package com.acmgrade.web.testsupport;

import com.acmgrade.common.api.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class ProtectedTestController {

    @GetMapping("/protected")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<String> protectedEndpoint() {
        return ApiResponse.success("ok");
    }
}
