package com.example.tenagasmart;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "bill_table")
public class Bill {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String month;
    public double units;
    public double rebate;
    public double totalCharges;
    public double finalCost;
}
