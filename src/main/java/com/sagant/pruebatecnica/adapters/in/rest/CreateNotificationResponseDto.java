package com.sagant.pruebatecnica.adapters.in.rest;

import com.sagant.pruebatecnica.common.enums.Channel;
import com.sagant.pruebatecnica.common.enums.NotificationStatus;
import com.sagant.pruebatecnica.common.enums.Priority;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class CreateNotificationResponseDto {
    @Schema(description = "Notification identifier", example = "2b3f9d2c-51d0-4f61-bd8b-5d2a0a6a1d9c")
    private UUID id;

    @Schema(description = "Recipient email or address", example = "user@example.com")
    private String recipient;

    @Schema(description = "Notification subject", example = "Demo")
    private String subject;

    @Schema(description = "Notification body", example = "Mensaje de prueba")
    private String body;

    @Schema(description = "Current notification status", example = "PENDING")
    private NotificationStatus status;

    @Schema(description = "Delivery channel", example = "EMAIL")
    private Channel channel;

    @Schema(description = "Notification priority", example = "HIGH")
    private Priority priority;

    @Schema(description = "Creation timestamp", example = "2026-06-04T10:15:30")
    private LocalDateTime createdAt;

    @Schema(description = "Processing timestamp, if already processed", example = "2026-06-04T10:16:00", nullable = true)
    private LocalDateTime processedAt;
}
