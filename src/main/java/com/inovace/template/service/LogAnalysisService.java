package com.inovace.template.service;

import com.inovace.template.domain.dto.LogBodyDto;
import com.inovace.template.domain.dto.LogResponseDto;

public interface LogAnalysisService {
    LogResponseDto analyzeLogs(LogBodyDto logBody);
}
