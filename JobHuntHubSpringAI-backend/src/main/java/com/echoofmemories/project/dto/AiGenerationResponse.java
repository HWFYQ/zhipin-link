package com.echoofmemories.project.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiGenerationResponse {

    private Integer status;

    private String content;

    private String message;

    public static AiGenerationResponse generating() {
        return new AiGenerationResponse(0, null, "生成中");
    }

    public static AiGenerationResponse success(String content) {
        return new AiGenerationResponse(1, content, "生成成功");
    }

    public static AiGenerationResponse failed(String message) {
        return new AiGenerationResponse(2, null, message);
    }
}
