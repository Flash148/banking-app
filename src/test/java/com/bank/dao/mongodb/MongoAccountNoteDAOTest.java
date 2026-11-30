package com.bank.dao.mongodb;
import com.bank.dao.AccountNoteDAO;
import com.bank.model.AccountNote;
import com.bank.util.MongoConnectionManager;

import org.bson.Document;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

class MongoAccountNoteDAOTest {
    private final AccountNoteDAO noteDAO = new MongoAccountNoteDAO();

    @BeforeAll
    static void checkMongoConnection(){
        MongoConnectionManager.getDatabase().runCommand(new Document("ping", 1));
    }

    //Generate account numbers to keep test records separate
    private int generateAccountNum(){
        return ThreadLocalRandom.current().nextInt(100000, Integer.MAX_VALUE);
    }

    private AccountNote createTestNote(int account_num, int employee_id){
        return new AccountNote(account_num, 5001, employee_id, "NOTE", "Test account Note", "This is a test account note", List.of("testing", "customer-service"));
    }

    //Tests the saving of the note and generation of the ID
    @Test 
    void createAccountNoteSuccessfully(){
        AccountNote note = createTestNote(generateAccountNum(), 12);
        noteDAO.create(note);

        assertNotNull(note.getID());
        assertFalse(note.getID().isEmpty());
    }

    //Tests the retrieval of the correct note using the ID
    @Test
    void findAccountNoteByID(){
        AccountNote note = createTestNote(generateAccountNum(), 12);
        noteDAO.create(note);

        Optional<AccountNote> result = noteDAO.findByID(note.getID());

        assertTrue(result.isPresent());

        AccountNote retrieved = result.get();
        
        assertEquals(note.getID(), retrieved.getID());
        assertEquals(note.getAccountNum(), retrieved.getAccountNum());
        assertEquals(note.getEmployeeID(), retrieved.getEmployeeID());
        assertEquals(note.getTitle(), retrieved.getTitle());
        assertEquals(note.getDescription(), retrieved.getDescription());
    }

    //Tests the retrieval of multiple notes belonging to one account
    @Test 
    void findAccountNotesByAccountNum(){
        int accountNum = generateAccountNum();
        AccountNote note1 = createTestNote(accountNum, 12);
        AccountNote note2 = createTestNote(accountNum,13);

        noteDAO.create(note1);
        noteDAO.create(note2);

        List<AccountNote> results = noteDAO.findByAccountNum(accountNum);

        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(note -> note.getAccountNum() == accountNum));
    }

    //Tests the retrieval of multiple notes created by the employee
    @Test 
    void findAccountNotesByEmployeeID(){
        int employee_id = generateAccountNum();

        AccountNote note1 = createTestNote(generateAccountNum(), employee_id);
        AccountNote note2 = createTestNote(generateAccountNum(), employee_id);

        noteDAO.create(note1);
        noteDAO.create(note2);

        List<AccountNote> results = noteDAO.findByEmployeeID(employee_id);

        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(note -> note.getEmployeeID() == employee_id));
    }
}
