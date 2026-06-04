package com.sagant.pruebatecnica.adapters.in.rest;

import com.sagant.pruebatecnica.application.port.in.CreateNotificationUseCase;
import com.sagant.pruebatecnica.common.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Operations for creating and listing notifications")
public class NotificationController {

    private final CreateNotificationUseCase createNotificationUseCase;

    public NotificationController(
            CreateNotificationUseCase createNotificationUseCase
    ) {
        this.createNotificationUseCase = createNotificationUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a notification",
            description = "Creates a pending notification for the configured worker to process."
    )
    @ApiResponse(
            responseCode = "201",
            description = "Notification created",
            content = @Content(schema = @Schema(implementation = CreateNotificationResponseDto.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid notification payload",
            content = @Content(schema = @Schema(implementation = ApiError.class))
    )
    public CreateNotificationResponseDto create(@Valid @RequestBody CreateNotificationRequestDto request) {
        log.info("NotificationController.create: {}", request);
        return createNotificationUseCase.create(request);
    }
}
