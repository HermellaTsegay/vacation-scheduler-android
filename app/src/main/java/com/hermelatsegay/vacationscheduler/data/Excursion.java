package com.hermelatsegay.vacationscheduler.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

import static androidx.room.ForeignKey.CASCADE;

@Entity(tableName = "excursions",
        foreignKeys = @ForeignKey(entity = Vacation.class,
                parentColumns = "vacationId",
                childColumns = "vacationId",
                onDelete = CASCADE))
public class Excursion {
    @PrimaryKey(autoGenerate = true)
    public int excursionId;

    public String title;
    public String date;
    public int vacationId;
}
