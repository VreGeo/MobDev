package com.example.uniproject.ui;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.example.uniproject.data.*;
import com.example.uniproject.data.entity.PrescriptionDrugEntity;
import com.example.uniproject.data.entity.TimeTermEntity;
import java.util.*;

public class RxViewModel extends AndroidViewModel {

    // FIELDS:
    private final RxRepository repo;
    public final LiveData<List<TimeTermEntity>> timeTerms;
    public final MediatorLiveData<List<PrescriptionDrugEntity>> activeDrugs = new MediatorLiveData<>();

    // Constructor
    public RxViewModel(@NonNull Application app) {
        super(app);
        repo = new RxRepository(AppDb.get(app));
        timeTerms = repo.observeTimeTerms();
        LiveData<List<PrescriptionDrugEntity>> all = repo.observeAllDrugs();

        // Recompute active drugs for today
        AppDb.io().execute(() -> {
            String today = isoToday();
            repo.recompute_is_activeSync(today);
        });

        activeDrugs.addSource(all, list -> recompute(list, timeTerms.getValue()));
        activeDrugs.addSource(timeTerms, terms -> recompute(all.getValue(), terms));
    }

    // METHODS:
    // ---> recompute: Filters and sorts the list of active drugs
    private void recompute(List<PrescriptionDrugEntity> drugs, List<TimeTermEntity> terms) {
        if (drugs == null) {
            activeDrugs.setValue(Collections.emptyList());
            return;
        }
        // Drug Sorting:
        Map<Integer,Integer> order = new HashMap<>();
        if (terms != null) for (TimeTermEntity t : terms) order.put(t.id, t.sortOrder);

        String today = isoToday();
        List<PrescriptionDrugEntity> out = new ArrayList<>();
        for (PrescriptionDrugEntity d : drugs) {
            boolean inRange = d.start_date.compareTo(today) <= 0 && d.end_date.compareTo(today) >= 0;
            if (inRange) out.add(d);
        }
        out.sort(Comparator.comparingInt(a -> {
            Integer v = order.get(a.time_term_id);
            return v != null ? v : Integer.MAX_VALUE;
        }));
        activeDrugs.setValue(out);
    }

    // ---> addDrug: Adds a new drug to the DB and validates input on a background thread
    public void addDrug(String short_name, String description, String startIso, String endIso,
                        int time_term_id, String doctor_name, String doctor_location) {
        // Checking for valid input:
        if (short_name == null || short_name.trim().isEmpty()) throw new IllegalArgumentException("Short name required");
        if (endIso.compareTo(startIso) < 0) throw new IllegalArgumentException("End date must be after start date");

        AppDb.io().execute(() -> {
            try {
                repo.addSync(new PrescriptionDrugEntity(
                        short_name.trim(),
                        trim(description),
                        startIso,
                        endIso,
                        time_term_id,
                        trim(doctor_name),
                        trim(doctor_location)
                ));
            } catch (Exception e) {
                android.util.Log.e("RxViewModel", "Insert failed", e);
            }
        });
    }

    // ---> drug: Exposes a single drug by uid as LiveData
    public LiveData<PrescriptionDrugEntity> drug(int uid) {
        return repo.observeDrug(uid);
    }

    // ---> deleteByUid: Deletes a drug by uid off the main thread
    public void deleteByUid(int uid, IntCallback onResult) {
        AppDb.io().execute(() -> {
            int rows = repo.deleteByIdSync(uid);
            if (onResult != null) onResult.accept(rows);
        });
    }

    // ---> receivedToday: Marks a drug as 'received today' off the main thread
    public void receivedToday(int uid, java.util.function.IntConsumer onResult) {
        AppDb.io().execute(() -> {
            String today = isoToday();
            int rows = repo.markReceivedTodaySync(uid, today);
            if (onResult != null) onResult.accept(rows);
        });
    }

    // ---> trim: Null-safe trimming for string fields
    private static String trim(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    // ---> isoToday: "yyyy-MM-dd" Formatted
    private static String isoToday() {
        java.text.SimpleDateFormat f =
                new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
        return f.format(new java.util.Date());
    }

    // ---> IntCallback: Notifies UI or code when an async task finishes passing back an integer result
    public interface IntCallback { void accept(int v); }
}