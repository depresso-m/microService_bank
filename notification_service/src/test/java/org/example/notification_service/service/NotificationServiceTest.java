package org.example.notification_service.service;

import org.example.notification_service.domain.Notification;
import org.example.notification_service.domain.NotificationStatus;
import org.example.notification_service.repository.NotificationRepository;
import org.example.notification_service.service.errors.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository repository;

    @InjectMocks
    private NotificationService service;

    private Notification testNotification;

    @BeforeEach
    void setUp() {
        testNotification = Notification.builder()
                .id(UUID.randomUUID())
                .recipientId("USER001")
                .type("TRANSACTION")
                .title("Test Notification")
                .message("Test message")
                .status(NotificationStatus.UNREAD)
                .build();
    }

    @Test
    void testCreateNotification_Success() {
        when(repository.save(any(Notification.class))).thenReturn(testNotification);

        Notification result = service.create(
                "USER001",
                "TRANSACTION",
                "Test Notification",
                "Test message",
                null
        );

        assertNotNull(result);
        assertEquals("USER001", result.getRecipientId());
        assertEquals("TRANSACTION", result.getType());
        assertEquals(NotificationStatus.UNREAD, result.getStatus());
        verify(repository, times(1)).save(any(Notification.class));
    }

    @Test
    void testGetNotification_Success() {
        when(repository.findById(testNotification.getId())).thenReturn(Optional.of(testNotification));

        Notification result = service.get(testNotification.getId());

        assertNotNull(result);
        assertEquals(testNotification.getId(), result.getId());
    }

    @Test
    void testGetNotification_NotFound() {
        when(repository.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> {
            service.get(UUID.randomUUID());
        });
    }

    @Test
    void testGetAllNotifications() {
        when(repository.findAll()).thenReturn(List.of(testNotification));

        List<Notification> result = service.getAll();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetByRecipient() {
        when(repository.findByRecipientIdOrderByCreatedAtDesc("USER001"))
                .thenReturn(List.of(testNotification));

        List<Notification> result = service.getByRecipient("USER001");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("USER001", result.get(0).getRecipientId());
    }

    @Test
    void testMarkAsRead_Success() {
        when(repository.findById(testNotification.getId())).thenReturn(Optional.of(testNotification));
        when(repository.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Notification result = service.markAsRead(testNotification.getId());

        assertEquals(NotificationStatus.READ, result.getStatus());
        assertNotNull(result.getReadAt());
        verify(repository, times(1)).save(any(Notification.class));
    }

    @Test
    void testMarkAsRead_AlreadyRead() {
        testNotification.setStatus(NotificationStatus.READ);
        when(repository.findById(testNotification.getId())).thenReturn(Optional.of(testNotification));

        Notification result = service.markAsRead(testNotification.getId());

        assertEquals(NotificationStatus.READ, result.getStatus());
        verify(repository, never()).save(any(Notification.class));
    }

    @Test
    void testDeleteNotification_Success() {
        when(repository.existsById(testNotification.getId())).thenReturn(true);

        service.delete(testNotification.getId());

        verify(repository, times(1)).deleteById(testNotification.getId());
    }

    @Test
    void testDeleteNotification_NotFound() {
        when(repository.existsById(any(UUID.class))).thenReturn(false);

        assertThrows(NotFoundException.class, () -> {
            service.delete(UUID.randomUUID());
        });
    }
}

