package com.inovace.template.domain.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
public class LogObjectDto {
    private LocalDateTime timestamp;
    private String level;
    private String service;
    private String message;
}
