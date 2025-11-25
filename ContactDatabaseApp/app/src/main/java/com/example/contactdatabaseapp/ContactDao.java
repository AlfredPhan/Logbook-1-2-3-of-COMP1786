// ContactDao.java
package com.example.contactdatabaseapp;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface ContactDao {

    @Insert
    void insert(Contact contact);

    @Update
    void update(Contact contact);

    @Delete
    void delete(Contact contact);

    @Query("SELECT * FROM contacts ORDER BY name ASC")
    List<Contact> getAllContacts();

    @Query("SELECT * FROM contacts WHERE id = :id")
    Contact getContactById(int id);

    @Query("DELETE FROM contacts")
    void deleteAllContacts();
}