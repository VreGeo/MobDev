package com.example.uniproject.data;

import androidx.lifecycle.LiveData;

import java.util.List;

public class RxRepository {

    private final AppDb db;

    public RxRepository(AppDb db) {
        this.db = db;
    }

    public LiveData<List<PrescriptionDrugEntity>> observeAllDrugs() {
        return db.drugDao().observeAll();
    }

    public LiveData<List<TimeTermEntity>> observeTimeTerms() {
        return db.timeTermDao().observeAll();
    }

    public long addSync(PrescriptionDrugEntity drug) {
        return db.drugDao().insert(drug);
    }

    public int deleteByIdSync(int id) {
        return db.drugDao().deleteById(id);
    }
}
