package com.example.uniproject.data.entity;

import android.content.ContentValues;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

// --- SQLite Table ------------------------
@Entity(
        tableName = "prescription_drug",
        foreignKeys = @ForeignKey(
                entity = TimeTermEntity.class,
                parentColumns = {"id"},
                childColumns = {"time_term_id"},
                onDelete = ForeignKey.RESTRICT
        ),
        indices = {@Index("time_term_id")}
)

public class PrescriptionDrugEntity {

    // FIELDS:
    @PrimaryKey(autoGenerate = true)
    public int uid;

    @ColumnInfo(name = "short_name")
    public String short_name;

    @Nullable
    public String description;

    @ColumnInfo(name = "start_date")
    public String start_date;

    @ColumnInfo(name = "end_date")
    public String end_date;

    @ColumnInfo(name = "time_term_id")
    public int time_term_id;

    @ColumnInfo(name = "doctor_name")
    @Nullable
    public String doctor_name;

    @ColumnInfo(name = "doctor_location")
    @Nullable
    public String doctor_location;

    @ColumnInfo(name = "is_active")
    public boolean is_active;

    @ColumnInfo(name = "last_date_received")
    @Nullable
    public String last_date_received;

    @ColumnInfo(name = "has_received_today")
    public boolean has_received_today;

    // ---- Constructors -----------------------------------
    @Ignore
    public PrescriptionDrugEntity() {}

    public PrescriptionDrugEntity(String short_name,
                                  @Nullable String description,
                                  String start_date,
                                  String end_date,
                                  int time_term_id,
                                  @Nullable String doctor_name,
                                  @Nullable String doctor_location) {
        this.short_name = short_name;
        this.description = description;
        this.start_date = start_date;
        this.end_date = end_date;
        this.time_term_id = time_term_id;
        this.doctor_name = doctor_name;
        this.doctor_location = doctor_location;
        this.is_active = false;
        this.last_date_received = null;
        this.has_received_today = false;
    }
    // ---- End of Constructors ---------------------------

    // METHODS: Creating a new PrescriptionDrugEntity Object contained in a ContentValue Object
    public static PrescriptionDrugEntity fromContentValues(ContentValues values) {
        PrescriptionDrugEntity drug = new PrescriptionDrugEntity();
        if (values.containsKey("uid"))
            drug.uid = values.getAsInteger("uid");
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
            drug.is_active = values.getAsBoolean("is_active");
        if (values.containsKey("last_date_received"))
            drug.last_date_received = values.getAsString("last_date_received");
        if (values.containsKey("has_received_today"))
            drug.has_received_today = values.getAsBoolean("has_received_today");
        return drug;
    }
}