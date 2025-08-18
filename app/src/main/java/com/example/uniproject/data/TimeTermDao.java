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

    // PrescriptionDrugDao.java
    @Query("SELECT * FROM prescription_drug WHERE uid = :id")
    LiveData<PrescriptionDrugEntity> observeById(int id);

    @Query("UPDATE prescription_drug SET last_date_received = :today, has_received_today = 1 WHERE uid = :id")
    int markReceivedToday(int id, String today);

}