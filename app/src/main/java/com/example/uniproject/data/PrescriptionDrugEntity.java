package com.example.uniproject.data;

import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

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

    @PrimaryKey(autoGenerate = true)
    public int uid;

    @ColumnInfo(name = "short_name")
    public String shortName;

    @Nullable
    public String description;

    @ColumnInfo(name = "start_date")
    public String startDate;

    @ColumnInfo(name = "end_date")
    public String endDate;

    @ColumnInfo(name = "time_term_id")
    public int timeTermId;

    @ColumnInfo(name = "doctor_name")
    @Nullable
    public String doctorName;

    @ColumnInfo(name = "doctor_location")
    @Nullable
    public String doctorLocation;

    @ColumnInfo(name = "is_active")
    public boolean isActive; // ενημερώνεται στο background

    @ColumnInfo(name = "last_date_received")
    @Nullable
    public String lastDateReceived;

    @ColumnInfo(name = "has_received_today")
    public boolean hasReceivedToday;

    public PrescriptionDrugEntity(String shortName,
                                  String description,
                                  String startDate,
                                  String endDate,
                                  int timeTermId,
                                  String doctorName,
                                  String doctorLocation) {
        this.shortName = shortName;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.timeTermId = timeTermId;
        this.doctorName = doctorName;
        this.doctorLocation = doctorLocation;
        this.isActive = false;
        this.lastDateReceived = null;
        this.hasReceivedToday = false;
    }
}