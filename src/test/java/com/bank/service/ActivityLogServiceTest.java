package com.bank.service;

import com.bank.dao.ActivityLogDAO;
import com.bank.model.ActivityLog;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActivityLogServiceTest {

    @Mock
    private ActivityLogDAO activityLogDAO;

    private ActivityLogService activityLogService;

    @BeforeEach
    void setUp() {
        activityLogService = new ActivityLogService(activityLogDAO);
    }

    @Test
    void successfullyRecordsActivity() {
        // Act
        activityLogService.recordActivity(
            10001,
            5001,
            2001,
            "ACCOUNT_UPDATE",
            "Customer account updated",
            "Employee updated customer account information.",
            List.of("account-update")
        );

        // Assert
        ArgumentCaptor<ActivityLog> captor =
            ArgumentCaptor.forClass(ActivityLog.class);

        verify(activityLogDAO).create(captor.capture());

        ActivityLog savedLog = captor.getValue();

        assertEquals(10001, savedLog.getAccountNum());
        assertEquals(5001, savedLog.getTransactionID());
        assertEquals(2001, savedLog.getEmployeeID());
        assertEquals("ACCOUNT_UPDATE", savedLog.getType());
        assertEquals("Customer account updated", savedLog.getTitle());
        assertEquals(
            "Employee updated customer account information.",
            savedLog.getDescription()
        );
        assertEquals(List.of("account-update"), savedLog.getTags());
        assertNotNull(savedLog.getCreatedAt());
    }

    @Test
    void rejectsInvalidAccountNumber() {
        // Act and Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> activityLogService.recordActivity(
                0, 5001, 2001,
                "ACCOUNT_UPDATE",
                "Account updated",
                "Employee updated account information.",
                List.of("account-update")
            )
        );

        verifyNoInteractions(activityLogDAO);
    }

    @Test
    void rejectsInvalidEmployeeID() {
        // Act and Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> activityLogService.recordActivity(
                10001, 5001, 0,
                "ACCOUNT_UPDATE",
                "Account updated",
                "Employee updated account information.",
                List.of("account-update")
            )
        );

        verifyNoInteractions(activityLogDAO);
    }

    @Test
    void rejectsBlankTitle() {
        // Act and Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> activityLogService.recordActivity(
                10001, 5001, 2001,
                "ACCOUNT_UPDATE",
                " ",
                "Employee updated account information.",
                List.of("account-update")
            )
        );

        verifyNoInteractions(activityLogDAO);
    }

    @Test
    void rejectsBlankDescription() {
        // Act and Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> activityLogService.recordActivity(
                10001, 5001, 2001,
                "ACCOUNT_UPDATE",
                "Account updated",
                " ",
                List.of("account-update")
            )
        );

        verifyNoInteractions(activityLogDAO);
    }

    @Test
    void normalizesTagsAndRemovesDuplicates() {

        activityLogService.recordActivity(
            10001,
            5001,
            2001,
            "ACCOUNT_UPDATE",
            "Customer account updated",
            "Employee updated customer account information.",
            List.of(
                "ACCOUNT-UPDATE",
                " account-update ",
                "Account-Update"
            )
        );

        ArgumentCaptor<ActivityLog> captor =
            ArgumentCaptor.forClass(ActivityLog.class);

        verify(activityLogDAO).create(captor.capture());

        ActivityLog savedLog = captor.getValue();

        assertEquals(
            List.of("account-update"),
            savedLog.getTags()
        );
    }

    @Test
    void rejectsUnapprovedTag() {
        // Act and Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> activityLogService.recordActivity(
                10001,
                5001,
                2001,
                "ACCOUNT_UPDATE",
                "Customer account updated",
                "Employee updated customer account information.",
                List.of("unapproved-tag")
            )
        );

        verifyNoInteractions(activityLogDAO);
    }

    @Test
    void successfullyFindsActivityByID() {
        // Arrange
        ActivityLog log = new ActivityLog(
            10001,
            5001,
            2001,
            "ACCOUNT_UPDATE",
            "Customer account updated",
            "Employee updated customer account information.",
            List.of("account-update")
        );

        when(activityLogDAO.findByID("log123"))
            .thenReturn(Optional.of(log));

        // Act
        Optional<ActivityLog> result =
            activityLogService.getActivityByID("log123");

        // Assert
        assertTrue(result.isPresent());
        assertEquals(log, result.get());

        verify(activityLogDAO).findByID("log123");
    }

    @Test
    void successfullyFindsActivitiesByAccountNumber() {
        // Arrange
        when(activityLogDAO.findByAccountNum(10001))
            .thenReturn(List.of());

        // Act
        List<ActivityLog> result =
            activityLogService.getActivitiesByAccount(10001);

        // Assert
        assertNotNull(result);
        verify(activityLogDAO).findByAccountNum(10001);
    }

    @Test
    void successfullyFindsActivitiesByEmployeeID() {
        // Arrange
        when(activityLogDAO.findByEmployeeID(2001))
            .thenReturn(List.of());

        // Act
        List<ActivityLog> result =
            activityLogService.getActivitiesByEmployee(2001);

        // Assert
        assertNotNull(result);
        verify(activityLogDAO).findByEmployeeID(2001);
    }
}
