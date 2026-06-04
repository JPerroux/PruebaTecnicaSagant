package com.sagant.pruebatecnica.adapters.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sagant.pruebatecnica.application.port.in.CreateNotificationUseCase;
import com.sagant.pruebatecnica.common.enums.Channel;
import com.sagant.pruebatecnica.common.enums.NotificationStatus;
import com.sagant.pruebatecnica.common.enums.Priority;
import com.sagant.pruebatecnica.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
@Import(SecurityConfig.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CreateNotificationUseCase createNotificationUseCase;

    @Test
    void createReturnsCreatedNotification() throws Exception {
        UUID id = UUID.randomUUID();
        CreateNotificationResponseDto response = CreateNotificationResponseDto.builder()
                .id(id)
                .recipient("user@example.com")
                .subject("Demo")
                .body("Mensaje de prueba")
                .status(NotificationStatus.PENDING)
                .channel(Channel.EMAIL)
                .priority(Priority.HIGH)
                .createdAt(LocalDateTime.of(2026, 6, 4, 10, 15, 30))
                .build();
        when(createNotificationUseCase.create(any(CreateNotificationRequestDto.class))).thenReturn(response);

        CreateNotificationRequestDto request = CreateNotificationRequestDto.builder()
                .recipient("user@example.com")
                .subject("Demo")
                .body("Mensaje de prueba")
                .channel(Channel.EMAIL)
                .priority(Priority.HIGH)
                .build();

        mockMvc.perform(post("/api/notifications")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.recipient").value("user@example.com"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.channel").value("EMAIL"))
                .andExpect(jsonPath("$.priority").value("HIGH"));
    }

    @Test
    void createReturnsBadRequestWhenPayloadIsInvalid() throws Exception {
        mockMvc.perform(post("/api/notifications")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation error"))
                .andExpect(jsonPath("$.details", hasSize(5)));
    }

    @Test
    void createReturnsUnauthorizedWithoutJwt() throws Exception {
        CreateNotificationRequestDto request = CreateNotificationRequestDto.builder()
                .recipient("user@example.com")
                .subject("Demo")
                .body("Mensaje de prueba")
                .channel(Channel.EMAIL)
                .priority(Priority.HIGH)
                .build();

        mockMvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
