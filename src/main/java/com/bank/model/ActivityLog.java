package com.bank.model;

import java.time.Instant;
import java.util.List;

public class ActivityLog {
    
    private String id;
    private int account_num;
    private int transaction_id;
    private int employee_id;
    private String type;
    private String title;
    private String description;
    private List<String> tags;
    private Instant created_at;

    //For creating new records
    public ActivityLog(int account_num, int transaction_id, int employee_id,
                       String type, String title, String description, List<String> tags){
            
            this.account_num = account_num;
            this.transaction_id = transaction_id;
            this.employee_id = employee_id;
            this.type = type;
            this.title = title;
            this.description = description;
            this.tags = tags;
            this.created_at = Instant.now();
        }
        //Mainly for getting original timestamp instead of making a new one
        //When retrieving a record
    public ActivityLog(int account_num, int transaction_id, int employee_id,
                    String type, String title, String description, List<String> tags, Instant created_at) {

            this.account_num = account_num;
            this.transaction_id = transaction_id;
            this.employee_id = employee_id;
            this.type = type;
            this.title = title;
            this.description = description;
            this.tags = tags;
            this.created_at = created_at;
        }

        public String getID(){return id;}
        public void setID(String id){this.id = id;}
        public int getAccountNum(){return account_num;}
        public int getTransactionID(){return transaction_id;}
        public int getEmployeeID(){return employee_id;}
        public String getType(){return type;}
        public String getTitle(){return title;}
        public String getDescription(){return description;}
        public List<String> getTags(){return tags;}
        public Instant getCreatedAt(){return created_at;}
}
