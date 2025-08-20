package com.example.uniproject.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

@Dao
public interface TimeTermDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<TimeTermEntity> items);

    @Query("SELECT * FROM time_term ORDER BY sort_order ASC")
    LiveData<List<TimeTermEntity>> observeAll();

    @Query("SELECT * FROM time_term ORDER BY sort_order ASC")
    List<TimeTermEntity> getAllSync();

    @Query("SELECT COUNT(*) FROM time_term")
    int countSync();
}