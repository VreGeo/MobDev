package com.example.uniproject.data;

import android.content.ContentValues;
import android.database.Cursor;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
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
    int recomputeis_active(String today);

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


    // Optional: custom method to insert from ContentValues
    @Transaction
    default long insertFromContentValues(ContentValues values) {
        PrescriptionDrugEntity drug = PrescriptionDrugEntity.fromContentValues(values);
        return insert(drug);
    }

    @Query("UPDATE prescription_drug SET short_name=:short_name, description=:description, start_date=:start_date, end_date=:end_date, time_term_id=:time_term_id, doctor_name=:doctor_name, doctor_location=:doctor_location, is_active=:is_active, last_date_received=:last_date_received, has_received_today=:has_received_today WHERE uid=:id")
    int customUpdate(
            int id,
            String short_name,
            String description,
            String start_date,
            String end_date,
            Integer time_term_id,
            String doctor_name,
            String doctor_location,
            Boolean is_active,
            String last_date_received,
            Boolean has_received_today
    );


    @Transaction
    default int updateFromContentValues(int id, ContentValues values) {
        PrescriptionDrugEntity drug = getByIdSync(id);
        if (drug == null) return 0; // Not found

        // Now update fields from values (check each possible key)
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