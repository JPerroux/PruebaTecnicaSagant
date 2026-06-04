package com.sagant.pruebatecnica.adapters.in.rest;


import com.sagant.pruebatecnica.common.enums.Channel;
import com.sagant.pruebatecnica.common.enums.Priority;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateNotificationRequestDto {
    @Schema(description = "Recipient email or address", example = "user@example.com")
    @NotBlank
    private String recipient;

    @Schema(description = "Notification subject", example = "Demo")
    @NotBlank
    private String subject;

    @Schema(description = "Notification body", example = "Mensaje de prueba")
    @NotBlank
    private String body;

    @Schema(description = "Delivery channel", example = "EMAIL")
    @NotNull
    private Channel channel;

    @Schema(description = "Notification priority", example = "HIGH")
    @NotNull
    private Priority priority;
}
