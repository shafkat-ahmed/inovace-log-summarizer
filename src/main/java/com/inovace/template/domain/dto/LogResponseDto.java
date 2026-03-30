package com.inovace.template.domain.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
public class LogResponseDto {
    private String summary;
    private List<String> keyErrorSignatures;
    private String recommendation;
}
