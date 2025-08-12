package com.example.uniproject.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface PrescriptionDrugDao {

    @Insert
    long insert(PrescriptionDrugEntity drug);

    @Query("DELETE FROM prescription_drug WHERE uid = :id")
    int deleteById(int id);

    @Query("SELECT * FROM prescription_drug ORDER BY uid DESC")
    LiveData<List<PrescriptionDrugEntity>> observeAll();

    @Query("SELECT * FROM prescription_drug WHERE uid = :id")
    PrescriptionDrugEntity getByIdSync(int id);
}