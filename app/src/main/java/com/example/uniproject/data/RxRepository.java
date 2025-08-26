package com.example.uniproject.data;

import androidx.lifecycle.LiveData;

import com.example.uniproject.data.entity.PrescriptionDrugEntity;
import com.example.uniproject.data.entity.TimeTermEntity;

import java.util.List;

public class RxRepository {
    // FIELDS:
    private final AppDb db;

    // Constructor:
    public RxRepository(AppDb db) {
        this.db = db;
    }

    // METHODS:
    public long addSync(PrescriptionDrugEntity drug){
        return db.drugDao().insert(drug);
    }
    public LiveData<List<PrescriptionDrugEntity>> observeAllDrugs() {
        return db.drugDao().observeAll();
    }

    public LiveData<List<TimeTermEntity>> observeTimeTerms() {
        return db.timeTermDao().observeAll();
    }

    public int deleteByIdSync(int id) {
        return db.drugDao().deleteById(id);
    }

    public LiveData<PrescriptionDrugEntity> observeDrug(int id) { return db.drugDao().observeById(id); }
    public int markReceivedTodaySync(int id, String today) { return db.drugDao().markReceivedToday(id, today); }
    public int recompute_is_activeSync(String today){ return db.drugDao().recompute_is_active(today); }
    public int resetReceivedTodaySync(){ return db.drugDao().resetReceivedToday(); }
}