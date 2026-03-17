package com.schoolerp.dto.request;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
@Data public class AiChatRequest {
    @NotBlank private String question;
}
