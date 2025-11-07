package org.example.notification_service.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.notification_service.api.dto.CreateNotificationRequest;
import org.example.notification_service.domain.Notification;
import org.example.notification_service.domain.NotificationStatus;
import org.example.notification_service.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationService notificationService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCreateNotification() throws Exception {
        UUID notificationId = UUID.randomUUID();
        Notification notification = Notification.builder()
                .id(notificationId)
                .recipientId("USER001")
                .type("TRANSACTION")
                .title("Test Notification")
                .message("Test message")
                .status(NotificationStatus.UNREAD)
                .build();

        CreateNotificationRequest request = new CreateNotificationRequest(
                "USER001",
                "TRANSACTION",
                "Test Notification",
                "Test message",
                null
        );

        when(notificationService.create(any(), any(), any(), any(), any())).thenReturn(notification);

        mockMvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(notificationId.toString()))
                .andExpect(jsonPath("$.recipientId").value("USER001"));
    }

    @Test
    void testGetNotification() throws Exception {
        UUID notificationId = UUID.randomUUID();
        Notification notification = Notification.builder()
                .id(notificationId)
                .recipientId("USER001")
                .type("TRANSACTION")
                .title("Test Notification")
                .message("Test message")
                .status(NotificationStatus.UNREAD)
                .build();

        when(notificationService.get(notificationId)).thenReturn(notification);

        mockMvc.perform(get("/api/notifications/" + notificationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(notificationId.toString()))
                .andExpect(jsonPath("$.recipientId").value("USER001"));
    }

    @Test
    void testGetAllNotifications() throws Exception {
        Notification notification = Notification.builder()
                .id(UUID.randomUUID())
                .recipientId("USER001")
                .type("TRANSACTION")
                .title("Test Notification")
                .message("Test message")
                .status(NotificationStatus.UNREAD)
                .build();

        when(notificationService.getAll()).thenReturn(List.of(notification));

        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].recipientId").value("USER001"));
    }

    @Test
    void testGetNotificationsByRecipient() throws Exception {
        Notification notification = Notification.builder()
                .id(UUID.randomUUID())
                .recipientId("USER001")
                .type("TRANSACTION")
                .title("Test Notification")
                .message("Test message")
                .status(NotificationStatus.UNREAD)
                .build();

        when(notificationService.getByRecipient("USER001")).thenReturn(List.of(notification));

        mockMvc.perform(get("/api/notifications?recipientId=USER001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].recipientId").value("USER001"));
    }

    @Test
    void testMarkAsRead() throws Exception {
        UUID notificationId = UUID.randomUUID();
        Notification notification = Notification.builder()
                .id(notificationId)
                .status(NotificationStatus.READ)
                .build();

        when(notificationService.markAsRead(notificationId)).thenReturn(notification);

        mockMvc.perform(put("/api/notifications/" + notificationId + "/read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("READ"));
    }

    @Test
    void testDeleteNotification() throws Exception {
        UUID notificationId = UUID.randomUUID();
        doNothing().when(notificationService).delete(notificationId);

        mockMvc.perform(delete("/api/notifications/" + notificationId))
                .andExpect(status().isNoContent());
    }
}

