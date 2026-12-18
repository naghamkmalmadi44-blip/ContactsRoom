package com.example.contactsroom.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.contactsroom.data.AppDatabase;
import com.example.contactsroom.data.Contact;
import com.example.contactsroom.data.ContactDao;

import java.util.List;

public class ContactRepository {
    private final ContactDao contactDao;
    private final LiveData<List<Contact>> allContacts;

    public ContactRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        contactDao = db.contactDao();
        allContacts = contactDao.getAllContacts();
    }

    public LiveData<List<Contact>> getAllContacts() {
        return allContacts;
    }

    public LiveData<Contact> getContactById(int id) {
        return contactDao.getContactById(id);
    }

    public void insert(Contact contact) {
        AppDatabase.databaseWriteExecutor.execute(() -> contactDao.insert(contact));
    }

    public void update(Contact contact) {
        AppDatabase.databaseWriteExecutor.execute(() -> contactDao.update(contact));
    }

    public void delete(Contact contact) {
        AppDatabase.databaseWriteExecutor.execute(() -> contactDao.delete(contact));
    }
}
