package com.inovace.template.controller.all;


import com.inovace.template.common.config.RateLimiterService;
import com.inovace.template.domain.dto.LogBodyDto;
import com.inovace.template.service.LogAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/summarize-logs")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class LogController {
    private final LogAnalysisService logAnalysisService;
    private final RateLimiterService rateLimiterService;

    @PostMapping()
    public ResponseEntity<?> summarizeLogs(@RequestBody LogBodyDto body) {
        if (!rateLimiterService.allowRequest()) {
            return ResponseEntity.status(429).body("Too many requests. Try again later.");
        }
        if(body == null || body.getLogs().isEmpty()) throw new IllegalArgumentException("body is null/empty");
        return ResponseEntity.ok().body(logAnalysisService.analyzeLogs(body));
    }
}
