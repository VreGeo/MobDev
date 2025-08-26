package com.example.uniproject.work;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.example.uniproject.data.AppDb;
import com.example.uniproject.data.entity.PrescriptionDrugEntity;
import com.example.uniproject.data.RxRepository;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RxPeriodicWorker extends Worker {
    // Constructor:
    public RxPeriodicWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }


    // METHODS:
    // --> doWork: Runs periodically in the background performing maintenance on prescription drugs data
    @NonNull
    @Override
    public Result doWork() {
        try {
            String today = isoToday();
            RxRepository repository = new RxRepository(AppDb.get(getApplicationContext()));
            repository.resetReceivedTodaySync();    // Resets all "has_received_today" flags for all drugs to false

            List<PrescriptionDrugEntity> drugs = AppDb.get(getApplicationContext())
                    .drugDao().getAllSync();

            for (PrescriptionDrugEntity drug : drugs) {
                boolean changed = false;

                // Check if it should be active
                boolean is_active = isDrugActive(drug, today);
                if (drug.is_active != is_active) {
                    drug.is_active = is_active;
                    changed = true;
                }

                // Check if "received today" should be reset
                if (!today.equals(drug.last_date_received)) {
                    drug.has_received_today = false;
                    changed = true;
                }

                // Update if needed
                if (changed) {
                    AppDb.get(getApplicationContext()).drugDao().update(drug);
                }
            }

            return Result.success();
        } catch (Exception e) {
            return Result.retry();
        }
    }

    // ---> isDrugActive: Checks if a drug is active
    private boolean isDrugActive(PrescriptionDrugEntity drug, String today) {
        return (drug.start_date.compareTo(today) <= 0) && (drug.end_date.compareTo(today) >= 0);
    }

    // ---> isoToday: "yyyy-MM-dd" Formatted
    private static String isoToday() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }
}