package com.example.tenagasmart;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface BillDao {
    @Insert
    void insert(Bill bill);

    @Query("SELECT * FROM bill_table")
    List<Bill> getAllBills();

    @Update
    void update(Bill bill);

    @Delete
    void delete(Bill bill);
}