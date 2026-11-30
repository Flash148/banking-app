package com.bank.dao.mongodb;

import com.bank.dao.AccountNoteDAO;
import com.bank.model.AccountNote;
import com.bank.util.MongoConnectionManager;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class MongoAccountNoteDAO implements AccountNoteDAO{
    private final MongoCollection<Document> collection;

    public MongoAccountNoteDAO(){
        MongoDatabase database = MongoConnectionManager.getDatabase();
        collection = database.getCollection("account_notes");
    }

    @Override 
    public void create(AccountNote note){
        Document document = new Document().append("account_num", note.getAccountNum())
                                          .append("transaction_id", note.getTransactionID())
                                          .append("employee_id", note.getEmployeeID())
                                          .append("type", note.getType())
                                          .append("title", note.getTitle())
                                          .append("description", note.getDescription())
                                          .append("tags", note.getTags())
                                          .append("created_at", Date.from(note.getCreatedAt()));
        //Saves the document to MongoDB
        collection.insertOne(document);

        //Storing MongoDB's generated ID
        note.setID(document.getObjectId("_id").toHexString());
    }

    //Converts a MongoDB document into an AccountNote object for use in
    //Overrided methods
    private AccountNote convertDocument(Document document){
        AccountNote note = new AccountNote(document.getInteger("account_num"), document.getInteger("transaction_id"),
                                           document.getInteger("employee_id"), document.getString("type"),
                                           document.getString("title"), document.getString("description"), 
                                           document.getList("tags", String.class), document.getDate("created_at").toInstant()
                                        );

        note.setID(document.getObjectId("_id").toHexString());

        return note;
    }

    @Override
    public Optional<AccountNote> findByID(String id){
        Document document = collection.find(new Document("_id", new ObjectId(id))).first();
        if(document == null){return Optional.empty();}
        
        return Optional.of(convertDocument(document));
    }

    @Override
    public List<AccountNote> findByAccountNum(int account_num){
        List<AccountNote> notes = new ArrayList<>();
        for(Document document : collection.find(new Document("account_num", account_num))){
            notes.add(convertDocument(document));
        }
        return notes;
    }

    @Override
    public List<AccountNote> findByEmployeeID(int employee_id){
        List<AccountNote> notes = new ArrayList<>();
        for(Document document : collection.find(new Document("employee_id", employee_id))){
            notes.add(convertDocument(document));
        }
        return notes;
    }

    @Override
    public List<AccountNote> findByAnyTag(List<String> tags){
        List<AccountNote> results = new ArrayList<>();

        for(Document document : collection.find(new Document("tags", new Document("$in", tags)))){
            results.add(convertDocument(document));
        }
        return results;
    }
}
