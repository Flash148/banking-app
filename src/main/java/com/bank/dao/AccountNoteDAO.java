package com.bank.dao;

import com.bank.model.AccountNote;
import java.util.List;
import java.util.Optional;

public interface AccountNoteDAO {
    
    //This is for saving a new account note
    void create(AccountNote note);

    //Finding a note using the MongoDB ID
    Optional<AccountNote> findByID(String id);

    //Finding notes associated with an account
    List<AccountNote> findByAccountNum(int account_num);

    //Finding notes associated with an employee
    List<AccountNote> findByEmployeeID(int employee_id);

    List<AccountNote> findByAnyTag(List<String> tags);
}
