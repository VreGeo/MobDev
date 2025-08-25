package com.example.uniproject.ui;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.example.uniproject.data.*;
import java.util.*;

public class RxViewModel extends AndroidViewModel {
    private final RxRepository repo;
    public final LiveData<List<TimeTermEntity>> timeTerms;
    public final MediatorLiveData<List<PrescriptionDrugEntity>> activeDrugs = new MediatorLiveData<>();

    public RxViewModel(@NonNull Application app) {
        super(app);
        repo = new RxRepository(AppDb.get(app));
        timeTerms = repo.observeTimeTerms();
        LiveData<List<PrescriptionDrugEntity>> all = repo.observeAllDrugs();

        // recompute active drugs for today
        AppDb.io().execute(() -> {
            String today = isoToday();
            repo.recomputeis_activeSync(today);
        });

        activeDrugs.addSource(all, list -> recompute(list, timeTerms.getValue()));
        activeDrugs.addSource(timeTerms, terms -> recompute(all.getValue(), terms));
    }

    private void recompute(List<PrescriptionDrugEntity> drugs, List<TimeTermEntity> terms) {
        if (drugs == null) {
            activeDrugs.setValue(Collections.emptyList());
            return;
        }
        String today = isoToday();

        Map<Integer,Integer> order = new HashMap<>();
        if (terms != null) for (TimeTermEntity t : terms) order.put(t.id, t.sortOrder);

        List<PrescriptionDrugEntity> out = new ArrayList<>();
        for (PrescriptionDrugEntity d : drugs) {
            boolean inRange = d.start_date.compareTo(today) <= 0 && d.end_date.compareTo(today) >= 0;
            if (inRange) out.add(d);
        }
        out.sort(Comparator.comparingInt(a -> order.getOrDefault(a.time_term_id, Integer.MAX_VALUE)));
        activeDrugs.setValue(out);
    }

    public void addDrug(String short_name, String description, String startIso, String endIso,
                        int time_term_id, String doctor_name, String doctor_location) {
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


    public LiveData<PrescriptionDrugEntity> drug(int uid) {
        return repo.observeDrug(uid);
    }

    public interface IntCallback { void accept(int v); }

    public void deleteByUid(int uid, IntCallback onResult) {
        AppDb.io().execute(() -> {
            int rows = repo.deleteByIdSync(uid);
            if (onResult != null) onResult.accept(rows);
        });
    }

    public void receivedToday(int uid, java.util.function.IntConsumer onResult) {
        AppDb.io().execute(() -> {
            String today = isoToday();
            int rows = repo.markReceivedTodaySync(uid, today);
            if (onResult != null) onResult.accept(rows);
        });
    }

    private static String trim(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    private static String isoToday() {
        java.text.SimpleDateFormat f =
                new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
        return f.format(new java.util.Date());
    }
}