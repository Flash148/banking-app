package com.bank.dao.mongodb;
import com.bank.dao.ActivityLogDAO;
import com.bank.model.ActivityLog;
import com.bank.util.MongoConnectionManager;

import org.bson.Document;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

class MongoActivityLogDAOTest {
    private final ActivityLogDAO logDAO = new MongoActivityLogDAO();

    @BeforeAll
    static void checkMongoConnection(){
        MongoConnectionManager.getDatabase().runCommand(new Document("ping", 1));
    }

    //Generate account numbers to keep test records separate
    private int generateAccountNum(){
        return ThreadLocalRandom.current().nextInt(100000, Integer.MAX_VALUE);
    }

    private ActivityLog createTestlog(int account_num, int employee_id){
        return new ActivityLog(account_num, 5001, employee_id, "LOG", "Test activity log", "This is a test activity log", List.of("testing", "customer-service"));
    }

    //Tests the saving of the log and generation of the ID
    @Test 
    void createActivityLogSuccessfully(){
        ActivityLog log = createTestlog(generateAccountNum(), 12);
        logDAO.create(log);

        assertNotNull(log.getID());
        assertFalse(log.getID().isEmpty());
    }

    //Tests the retrieval of the correct log using the ID
    @Test
    void findActivityLogByID(){
        ActivityLog log = createTestlog(generateAccountNum(), 12);
        logDAO.create(log);

        Optional<ActivityLog> result = logDAO.findByID(log.getID());

        assertTrue(result.isPresent());

        ActivityLog retrieved = result.get();
        
        assertEquals(log.getID(), retrieved.getID());
        assertEquals(log.getAccountNum(), retrieved.getAccountNum());
        assertEquals(log.getEmployeeID(), retrieved.getEmployeeID());
        assertEquals(log.getTitle(), retrieved.getTitle());
        assertEquals(log.getDescription(), retrieved.getDescription());
    }

    //Tests the retrieval of multiple logs belonging to one account
    @Test 
    void findActivityLogsByAccountNum(){
        int accountNum = generateAccountNum();
        ActivityLog log1 = createTestlog(accountNum, 12);
        ActivityLog log2 = createTestlog(accountNum,13);

        logDAO.create(log1);
        logDAO.create(log2);

        List<ActivityLog> results = logDAO.findByAccountNum(accountNum);

        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(log -> log.getAccountNum() == accountNum));
    }

    //Tests the retrieval of multiple logs created by the employee
    @Test 
    void findActivityLogsByEmployeeID(){
        int employee_id = generateAccountNum();

        ActivityLog log1 = createTestlog(generateAccountNum(), employee_id);
        ActivityLog log2 = createTestlog(generateAccountNum(), employee_id);

        logDAO.create(log1);
        logDAO.create(log2);

        List<ActivityLog> results = logDAO.findByEmployeeID(employee_id);

        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(log -> log.getEmployeeID() == employee_id));
    }
}
