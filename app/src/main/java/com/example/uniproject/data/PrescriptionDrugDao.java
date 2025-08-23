package com.example.uniproject.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface PrescriptionDrugDao {
    @Insert
    long insert(PrescriptionDrugEntity entity);

    @Query("DELETE FROM prescription_drug WHERE uid = :id")
    int deleteById(int id);

    @Query("SELECT * FROM prescription_drug ORDER BY uid DESC")
    LiveData<List<PrescriptionDrugEntity>> observeAll();

    @Query("SELECT * FROM prescription_drug WHERE uid = :id")
    PrescriptionDrugEntity getByIdSync(int id);

    @Query("SELECT * FROM prescription_drug WHERE uid = :id")
    LiveData<PrescriptionDrugEntity> observeById(int id);

    @Query("UPDATE prescription_drug SET last_date_received = :today, has_received_today = 1 WHERE uid = :id")
    int markReceivedToday(int id, String today);

    @Query("UPDATE prescription_drug SET is_active = CASE WHEN start_date <= :today AND end_date >= :today THEN 1 ELSE 0 END")
    int recomputeIsActive(String today);

    @Query("UPDATE prescription_drug SET has_received_today = 0")
    int resetReceivedToday();

    @Query("SELECT * FROM prescription_drug")
    List<PrescriptionDrugEntity> getAllSync();

    @Update
    void update(List<PrescriptionDrugEntity> drugs);
}