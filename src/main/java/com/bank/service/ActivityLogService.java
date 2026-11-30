package com.bank.service;

import com.bank.dao.ActivityLogDAO;
import com.bank.model.ActivityLog;
import com.bank.util.NoteTags;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Locale;

public class ActivityLogService {
    private final ActivityLogDAO logDAO;

    public ActivityLogService(ActivityLogDAO logDAO){
        if(logDAO == null) {throw new IllegalArgumentException("ActivityLogDAO cannot be null.");}
        this.logDAO = logDAO;
    }

    private void validateActivity(int account_num, int employee_id, String type,
                                  String title, String description){

        if(account_num <= 0){throw new IllegalArgumentException("Invalid account number.");}
        if(employee_id <= 0){throw new IllegalArgumentException("Invalid employee ID.");}
        if(type == null || type.isBlank()){throw new IllegalArgumentException("log type is required.");}
        if(title == null || title.isBlank()){throw new IllegalArgumentException("log title is required.");}
        if(description == null || description.isBlank()){throw new IllegalArgumentException("log description is required.");}
    }

    private List<String> normalizeTags(List<String> tags) {

    if (tags == null || tags.isEmpty()) {
        return List.of();
    }

    List<String> normalizedTags = new ArrayList<>();

    for (String tag : tags) {

        if (tag == null || tag.isBlank()) {
            throw new IllegalArgumentException(
                "Tags cannot be null or empty."
            );
        }

        String normalized = tag.trim().toLowerCase(Locale.ROOT);

        if (!NoteTags.isAllowed(normalized)){throw new IllegalArgumentException("Invalid tag:" + normalized);}
        if (!normalizedTags.contains(normalized)){normalizedTags.add(normalized);
        }
    }

    return normalizedTags;
    }

    //Records employee action on customer account
    public void recordActivity(int account_num, int transaction_id, int employee_id,
                            String type, String title, String description,
                            List<String> tags) {

        validateActivity(account_num, employee_id, type, title, description);

        List<String> normalizedTags = normalizeTags(tags);

        ActivityLog log = new ActivityLog(
            account_num,
            transaction_id,
            employee_id,
            type,
            title,
            description,
            normalizedTags
        );

        logDAO.create(log);
    }

    //Retrieves an activity log using the MongoID
    public Optional<ActivityLog> getActivityByID(String id){
        if(id == null || id.isBlank()){throw new IllegalArgumentException("Activity log ID cannot be empty");}
        return logDAO.findByID(id);
    }

    //Retrieves activity logs associated with an account
    public List<ActivityLog> getActivitiesByAccount(int account_num){
        if(account_num <= 0){throw new IllegalArgumentException("Invalid account number");}
        return logDAO.findByAccountNum(account_num);
    }

    //Retrieves logs written by an employee
    public List<ActivityLog> getActivitiesByEmployee(int employee_id){
        if(employee_id <= 0){throw new IllegalArgumentException("Invalid employee ID.");}
        return logDAO.findByEmployeeID(employee_id);
    }
}
