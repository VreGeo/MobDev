package com.example.uniproject.data.dao;

import android.content.ContentValues;
import android.database.Cursor;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.uniproject.data.entity.PrescriptionDrugEntity;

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
    int recompute_is_active(String today);

    @Query("UPDATE prescription_drug SET has_received_today = 0")
    int resetReceivedToday();

    @Query("SELECT * FROM prescription_drug")
    List<PrescriptionDrugEntity> getAllSync();

    @Update
    void update(List<PrescriptionDrugEntity> drugs);

    @Update
    int update(PrescriptionDrugEntity drug);

    @Query("SELECT * FROM prescription_drug")
    Cursor getAllAsCursor();

    @Query("SELECT * FROM prescription_drug WHERE uid = :id")
    Cursor getByIdAsCursor(int id);


    @Transaction
    default long insertFromContentValues(ContentValues values) {
        PrescriptionDrugEntity drug = PrescriptionDrugEntity.fromContentValues(values);
        return insert(drug);
    }

    @Transaction
    default int updateFromContentValues(int id, ContentValues values) {
        PrescriptionDrugEntity drug = getByIdSync(id);
        if (drug == null) return 0;
        // Updates fields from values
        if (values.containsKey("short_name"))
            drug.short_name = values.getAsString("short_name");
        if (values.containsKey("description"))
            drug.description = values.getAsString("description");
        if (values.containsKey("start_date"))
            drug.start_date = values.getAsString("start_date");
        if (values.containsKey("end_date"))
            drug.end_date = values.getAsString("end_date");
        if (values.containsKey("time_term_id"))
            drug.time_term_id = values.getAsInteger("time_term_id");
        if (values.containsKey("doctor_name"))
            drug.doctor_name = values.getAsString("doctor_name");
        if (values.containsKey("doctor_location"))
            drug.doctor_location = values.getAsString("doctor_location");
        if (values.containsKey("is_active"))
            drug.is_active = values.getAsBoolean("is_active") != null ? values.getAsBoolean("is_active") : false;
        if (values.containsKey("last_date_received"))
            drug.last_date_received = values.getAsString("last_date_received");
        if (values.containsKey("has_received_today"))
            drug.has_received_today = values.getAsBoolean("has_received_today") != null ? values.getAsBoolean("has_received_today") : false;

        return update(drug);
    }
}