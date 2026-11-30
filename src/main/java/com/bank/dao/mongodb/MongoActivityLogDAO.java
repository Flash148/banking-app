package com.bank.dao.mongodb;

import com.bank.dao.ActivityLogDAO;
import com.bank.model.ActivityLog;
import com.bank.util.MongoConnectionManager;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class MongoActivityLogDAO implements ActivityLogDAO{
    private final MongoCollection<Document> collection;

    public MongoActivityLogDAO(){
        MongoDatabase database = MongoConnectionManager.getDatabase();
        collection = database.getCollection("account_logs");
    }

    @Override 
    public void create(ActivityLog log){
        Document document = new Document().append("account_num", log.getAccountNum())
                                          .append("transaction_id", log.getTransactionID())
                                          .append("employee_id", log.getEmployeeID())
                                          .append("type", log.getType())
                                          .append("title", log.getTitle())
                                          .append("description", log.getDescription())
                                          .append("tags", log.getTags())
                                          .append("created_at", Date.from(log.getCreatedAt()));
        //Saves the document to MongoDB
        collection.insertOne(document);

        //Storing MongoDB's generated ID
        log.setID(document.getObjectId("_id").toHexString());
    }

    //Converts a MongoDB document into an ActivityLog object for use in
    //Overrided methods
    private ActivityLog convertDocument(Document document){
        ActivityLog log = new ActivityLog(document.getInteger("account_num"), document.getInteger("transaction_id"),
                                           document.getInteger("employee_id"), document.getString("type"),
                                           document.getString("title"), document.getString("description"), 
                                           document.getList("tags", String.class), document.getDate("created_at").toInstant()
                                        );

        log.setID(document.getObjectId("_id").toHexString());

        return log;
    }

    @Override
    public Optional<ActivityLog> findByID(String id){
        Document document = collection.find(new Document("_id", new ObjectId(id))).first();
        if(document == null){return Optional.empty();}
        
        return Optional.of(convertDocument(document));
    }

    @Override
    public List<ActivityLog> findByAccountNum(int account_num){
        List<ActivityLog> logs = new ArrayList<>();
        for(Document document : collection.find(new Document("account_num", account_num))){
            logs.add(convertDocument(document));
        }
        return logs;
    }

    @Override
    public List<ActivityLog> findByEmployeeID(int employee_id){
        List<ActivityLog> logs = new ArrayList<>();
        for(Document document : collection.find(new Document("employee_id", employee_id))){
            logs.add(convertDocument(document));
        }
        return logs;
    }
}
