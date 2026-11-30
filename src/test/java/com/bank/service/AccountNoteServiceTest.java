package com.bank.service;

import com.bank.dao.AccountNoteDAO;
import com.bank.model.AccountNote;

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
class AccountNoteServiceTest {
    
    @Mock 
    private AccountNoteDAO noteDAO;
    private AccountNoteService noteService;

    @BeforeEach
    void setUp() {
        noteService = new AccountNoteService(noteDAO);
    }

    @Test
    void successfullyCreatesNote() {
        // Arrange
        AccountNote note = new AccountNote(
            10001,
            5001,
            2001,
            "CUSTOMER_SERVICE",
            "Customer requested information",
            "Customer asked about account activity.",
            List.of("customer-request")
        );

        // Act
        noteService.createNote(note);

        // Assert
        ArgumentCaptor<AccountNote> captor =
            ArgumentCaptor.forClass(AccountNote.class);

        verify(noteDAO).create(captor.capture());

        AccountNote savedNote = captor.getValue();

        assertEquals(10001, savedNote.getAccountNum());
        assertEquals(5001, savedNote.getTransactionID());
        assertEquals(2001, savedNote.getEmployeeID());
        assertEquals("CUSTOMER_SERVICE", savedNote.getType());
        assertEquals("Customer requested information", savedNote.getTitle());
        assertEquals(
            "Customer asked about account activity.",
            savedNote.getDescription()
        );
        assertEquals(List.of("customer-request"), savedNote.getTags());
    }

    @Test
    void rejectsNullNote() {
        // Act and Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> noteService.createNote(null)
        );

        verifyNoInteractions(noteDAO);
    }

    @Test
    void rejectsInvalidAccountNumber() {
        // Arrange
        AccountNote note = new AccountNote(
            0, 5001, 2001,
            "CUSTOMER_SERVICE",
            "Customer request",
            "Customer requested assistance.",
            List.of("customer-request")
        );

        // Act and Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> noteService.createNote(note)
        );

        verifyNoInteractions(noteDAO);
    }

    @Test
    void rejectsInvalidEmployeeID() {
        // Arrange
        AccountNote note = new AccountNote(
            10001, 5001, 0,
            "CUSTOMER_SERVICE",
            "Customer request",
            "Customer requested assistance.",
            List.of("customer-request")
        );

        // Act and Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> noteService.createNote(note)
        );

        verifyNoInteractions(noteDAO);
    }

    @Test
    void rejectsBlankTitle() {
        // Arrange
        AccountNote note = new AccountNote(
            10001, 5001, 2001,
            "CUSTOMER_SERVICE",
            " ",
            "Customer requested assistance.",
            List.of("customer-request")
        );

        // Act and Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> noteService.createNote(note)
        );

        verifyNoInteractions(noteDAO);
    }

    @Test
    void rejectsBlankDescription() {
        // Arrange
        AccountNote note = new AccountNote(
            10001, 5001, 2001,
            "CUSTOMER_SERVICE",
            "Customer request",
            " ",
            List.of("customer-request")
        );

        // Act and Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> noteService.createNote(note)
        );

        verifyNoInteractions(noteDAO);
    }

    @Test
    void normalizesTagsAndRemovesDuplicates() {
        // Arrange
        AccountNote note = new AccountNote(
            10001, 5001, 2001,
            "CUSTOMER_SERVICE",
            "Customer request",
            "Customer requested assistance.",
            List.of(
                " CUSTOMER-REQUEST ",
                "customer-request",
                " WIRE-TRANSFER "
            )
        );

        // Act
        noteService.createNote(note);

        // Assert
        ArgumentCaptor<AccountNote> captor =
            ArgumentCaptor.forClass(AccountNote.class);

        verify(noteDAO).create(captor.capture());

        assertEquals(
            List.of("customer-request", "wire-transfer"),
            captor.getValue().getTags()
        );
    }

    @Test
    void rejectsUnapprovedTag() {
        // Arrange
        AccountNote note = new AccountNote(
            10001, 5001, 2001,
            "CUSTOMER_SERVICE",
            "Customer request",
            "Customer requested assistance.",
            List.of("unapproved-tag")
        );

        // Act and Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> noteService.createNote(note)
        );

        verifyNoInteractions(noteDAO);
    }

    @Test
    void successfullyFindsNoteByID() {
        // Arrange
        AccountNote note = new AccountNote(
            10001, 5001, 2001,
            "CUSTOMER_SERVICE",
            "Customer request",
            "Customer requested assistance.",
            List.of("customer-request")
        );

        when(noteDAO.findByID("note123"))
            .thenReturn(Optional.of(note));

        // Act
        Optional<AccountNote> result =
            noteService.getNoteByID("note123");

        // Assert
        assertTrue(result.isPresent());
        assertEquals(note, result.get());

        verify(noteDAO).findByID("note123");
    }

    @Test
    void successfullyFindsNotesByAccountNumber() {
        // Arrange
        when(noteDAO.findByAccountNum(10001))
            .thenReturn(List.of());

        // Act
        List<AccountNote> result =
            noteService.getNotesByAccount(10001);

        // Assert
        assertNotNull(result);
        verify(noteDAO).findByAccountNum(10001);
    }

    @Test
    void successfullyFindsNotesByEmployeeID() {
        // Arrange
        when(noteDAO.findByEmployeeID(2001))
            .thenReturn(List.of());

        // Act
        List<AccountNote> result =
            noteService.getNotesByEmployee(2001);

        // Assert
        assertNotNull(result);
        verify(noteDAO).findByEmployeeID(2001);
    }

    @Test
    void successfullyFindsNotesByTags() {
        // Arrange
        List<String> tags = List.of(" CUSTOMER-REQUEST ");

        when(noteDAO.findByAnyTag(List.of("customer-request")))
            .thenReturn(List.of());

        // Act
        List<AccountNote> result =
            noteService.getNotesByTags(tags);

        // Assert
        assertNotNull(result);
        verify(noteDAO).findByAnyTag(List.of("customer-request"));
    }
}
