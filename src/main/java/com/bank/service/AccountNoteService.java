package com.bank.service;

import com.bank.dao.AccountNoteDAO;
import com.bank.model.AccountNote;
import com.bank.util.NoteTags;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Locale;

public class AccountNoteService {
    private final AccountNoteDAO noteDAO;

    public AccountNoteService(AccountNoteDAO noteDAO){
        if(noteDAO == null) {throw new IllegalArgumentException("AccountNoteDAO cannot be null.");}
        this.noteDAO = noteDAO;
    }

    //Trims tags, converts them to lowercase, and removes duplicate tags
    private List<String> normalizeTags(List<String> tags){
        if(tags == null || tags.isEmpty()){return new ArrayList<>();}

        List<String> normalizedTags = new ArrayList<>();

        for(String tag : tags){
            if(tag == null || tag.isBlank()){throw new IllegalArgumentException("Tags cannot be null or empty.");}

        String normalized = tag.trim().toLowerCase(java.util.Locale.ROOT);
        
        if(!NoteTags.isAllowed(normalized)){throw new IllegalArgumentException("Invalid tag: " + normalized);}
        if(!normalizedTags.contains(normalized)){normalizedTags.add(normalized);}
        }

        return normalizedTags;
    }

    private void validateNote(AccountNote note){
        if(note == null){throw new IllegalArgumentException("Account note cannot be null.");}
        if(note.getAccountNum() <= 0){throw new IllegalArgumentException("Invalid account number.");}
        if(note.getEmployeeID() <= 0){throw new IllegalArgumentException("Invalid employee ID.");}
        if(note.getType() == null || note.getType().isBlank()){throw new IllegalArgumentException("Note type is required.");}
        if(note.getTitle() == null || note.getTitle().isBlank()){throw new IllegalArgumentException("Note title is required.");}
        if(note.getDescription() == null || note.getDescription().isBlank()){throw new IllegalArgumentException("Note description is required.");}
    }

    //This creates the new account note after validating the information.
    public void createNote(AccountNote note){
        validateNote(note);

        //Normalize the tags before saving them
        List<String> normalizedTags = normalizeTags(note.getTags());

        AccountNote normalizedNote = new AccountNote(note.getAccountNum(), note.getTransactionID(),
                                                     note.getEmployeeID(), note.getType().trim(),
                                                     note.getTitle().trim(), note.getDescription(),
                                                     normalizedTags, note.getCreatedAt());

        noteDAO.create(normalizedNote);

        //Preserve the generated MongoDB ID on original object
        note.setID(normalizedNote.getID());
    }

    public Optional<AccountNote> getNoteByID(String id){
        if(id == null || id.isBlank()){throw new IllegalArgumentException("Note ID cannot be empty.");}

        return noteDAO.findByID(id);
    }

    //Retrieves notes associated with account
    public List<AccountNote> getNotesByAccount(int account_num){
        if(account_num <= 0){throw new IllegalArgumentException("Invalid account number.");}

        return noteDAO.findByAccountNum(account_num);
    }

    //Retrieves notes writted by employee
    public List<AccountNote> getNotesByEmployee(int employee_id){
        if(employee_id <= 0){throw new IllegalArgumentException("Invalid employee ID.");}

        return noteDAO.findByEmployeeID(employee_id);
    }

    //Searches through the tags
    public List<AccountNote> getNotesByTags(List<String> tags){
        List<String> normalized = normalizeTags(tags);
        if(normalized.isEmpty()){throw new IllegalArgumentException("At least one tag must be provided.");}
        return noteDAO.findByAnyTag(normalized);
    }
}
