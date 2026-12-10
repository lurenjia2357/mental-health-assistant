package org.example.mental_health_assistant_server.DTO.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UploadFileResponseDTO {
    private String filePath;
}
