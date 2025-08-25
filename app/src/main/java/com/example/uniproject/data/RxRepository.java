package com.example.uniproject.data;

import androidx.lifecycle.LiveData;

import java.util.List;

public class RxRepository {
    private final AppDb db;

    public RxRepository(AppDb db) {
        this.db = db;
    }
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
    public int recomputeis_activeSync(String today){ return db.drugDao().recomputeis_active(today); }
    public int resetReceivedTodaySync(){ return db.drugDao().resetReceivedToday(); }
}
