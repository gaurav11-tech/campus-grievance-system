package com.campus.grievance.service;

import com.campus.grievance.dto.NotificationDto;
import com.campus.grievance.entity.Notification;
import com.campus.grievance.entity.Role;
import com.campus.grievance.entity.User;
import com.campus.grievance.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    private User user;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        user = User.builder().id(10L).fullName("Test User").role(Role.STUDENT).build();
    }

    @Test
    void createNotification_Success() {
        notificationService.createNotification(user, "Test Alert", "Your ticket was updated", 100L);
        verify(notificationRepository, times(1)).save(any(Notification.class));
    }

    @Test
    void getUserNotifications_ReturnsList() {
        Notification notification = Notification.builder()
                .id(1L)
                .user(user)
                .title("Alert")
                .message("Test message")
                .isRead(false)
                .build();

        when(notificationRepository.findByUserIdOrderByCreatedAtDesc(10L))
                .thenReturn(Collections.singletonList(notification));

        List<NotificationDto> results = notificationService.getUserNotifications(10L);

        assertEquals(1, results.size());
        assertEquals("Alert", results.get(0).getTitle());
    }

    @Test
    void getUnreadCount_ReturnsCount() {
        when(notificationRepository.countByUserIdAndIsReadFalse(10L)).thenReturn(3L);
        long count = notificationService.getUnreadCount(10L);
        assertEquals(3L, count);
    }

    @Test
    void markAsRead_Success() {
        Notification notification = Notification.builder().id(1L).user(user).isRead(false).build();
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));

        notificationService.markAsRead(1L, 10L);

        assertTrue(notification.getIsRead());
        verify(notificationRepository, times(1)).save(notification);
    }

    @Test
    void markAllAsRead_Success() {
        Notification n1 = Notification.builder().id(1L).user(user).isRead(false).build();
        Notification n2 = Notification.builder().id(2L).user(user).isRead(false).build();

        when(notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(10L))
                .thenReturn(Arrays.asList(n1, n2));

        notificationService.markAllAsRead(10L);

        assertTrue(n1.getIsRead());
        assertTrue(n2.getIsRead());
        verify(notificationRepository, times(1)).saveAll(anyList());
    }
}
