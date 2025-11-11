package com.hermelatsegay.vacationscheduler.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "vacations")
public class Vacation {
    @PrimaryKey(autoGenerate = true)
    public int vacationId;

    public String title;
    public String hotel;
    public String startDate;
    public String endDate;
}
