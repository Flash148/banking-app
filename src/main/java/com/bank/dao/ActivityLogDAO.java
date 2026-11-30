package com.bank.dao;

import java.util.List;
import java.util.Optional;
import com.bank.model.ActivityLog;

public interface ActivityLogDAO {

    //This is for saving a new activity log
    void create(ActivityLog log);

    //Finding a log using the MongoDB ID
    Optional<ActivityLog> findByID(String id);

    //Finding logs associated with an account
    List<ActivityLog> findByAccountNum(int account_num);

    //Finding logs associated with an employee
    List<ActivityLog> findByEmployeeID(int employee_id);
}
