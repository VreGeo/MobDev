package com.example.uniproject.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "time_term")
public class TimeTermEntity {

    @PrimaryKey
    @NonNull
    public Integer id;

    @NonNull
    public TimeTermStatus name;

    @ColumnInfo(name = "sort_order")
    @NonNull
    public Integer sortOrder;

    public TimeTermEntity(Integer id, TimeTermStatus name, Integer sortOrder) {
        this.id = id;
        this.name = name;
        this.sortOrder = sortOrder;
    }
}


