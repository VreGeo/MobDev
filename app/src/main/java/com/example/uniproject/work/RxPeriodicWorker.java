package com.example.uniproject.work;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.uniproject.data.AppDb;
import com.example.uniproject.data.PrescriptionDrugEntity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RxPeriodicWorker extends Worker {
    public RxPeriodicWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            String today = isoToday();

            // Πάρε όλα τα φάρμακα (sync μέθοδος, βολεύει εδώ!)
            List<PrescriptionDrugEntity> drugs = AppDb.get(getApplicationContext())
                    .drugDao().getAllSync();

            boolean updatedAny = false;

            for (PrescriptionDrugEntity drug : drugs) {
                boolean changed = false;

                // Έλεγχος αν πρέπει να είναι ενεργό
                boolean is_active = isDrugActive(drug, today);
                if (drug.is_active != is_active) {
                    drug.is_active = is_active;
                    changed = true;
                }

                // Έλεγχος αν πρέπει να μηδενιστεί το "έλαβε σήμερα"
                if (!today.equals(drug.last_date_received)) {
                    drug.has_received_today = false;
                    changed = true;
                }

                // Κάνε update αν χρειάζεται
                if (changed) {
                    AppDb.get(getApplicationContext()).drugDao().update((List<PrescriptionDrugEntity>) drug);
                    updatedAny = true;
                }
            }

            // Μπορείς να κάνεις κάτι αν updatedAny==true (πχ. log)

            return Result.success();
        } catch (Exception e) {
            return Result.retry();
        }
    }

    // Ελέγχει αν το φάρμακο είναι "ενεργό" με βάση ημερομηνίες (και σήμερα)
    private boolean isDrugActive(PrescriptionDrugEntity drug, String today) {
        // start_date, end_date είναι strings τύπου "yyyy-MM-dd"
        return (drug.start_date.compareTo(today) <= 0) && (drug.end_date.compareTo(today) >= 0);
    }

    private static String isoToday() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }
}