package com.example.uniproject;

import android.content.ContentValues;
import android.database.Cursor;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.widget.EditText;
import androidx.appcompat.app.AlertDialog;
import android.widget.Button;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import java.util.concurrent.TimeUnit;
import android.widget.TextView;
import android.widget.Toast;
import android.net.Uri;
import com.example.uniproject.ui.RxViewModel;
import com.example.uniproject.work.RxPeriodicWorker;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.Calendar;
public class MainActivity extends AppCompatActivity {
    private RxViewModel vm;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        PeriodicWorkRequest workRequest =
                new PeriodicWorkRequest.Builder(RxPeriodicWorker.class, 1, TimeUnit.HOURS)
                        .build();
        vm = new ViewModelProvider(this).get(RxViewModel.class);

        RecyclerView recycler = findViewById(R.id.recycler);
        DrugAdapter adapter = new DrugAdapter();
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);
        vm.activeDrugs.observe(this, adapter::submitList);
        FloatingActionButton fabAdd = findViewById(R.id.fab_add);
        FloatingActionButton fabDelete = findViewById(R.id.fab_delete);

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "rx_periodic_worker",
                ExistingPeriodicWorkPolicy.KEEP, // Δεν το ξαναβάζει αν υπάρχει ήδη
                workRequest
        );

        fabAdd.setOnClickListener(v -> {
            AddDrugDialog.show(this, vm);
        });

        fabDelete.setOnClickListener(v -> showDeleteDialog());
        findViewById(R.id.btn_export).setOnClickListener(v -> showExportDialog());
        Button btnTestProvider = findViewById(R.id.btn_test_provider);
        btnTestProvider.setOnClickListener(v -> {
            try {
                testContentProviderCRUD();
            } catch (Exception e) {
                Toast.makeText(this, "ERR: " + e.getMessage(), Toast.LENGTH_LONG).show();
                e.printStackTrace();
            }
        });
    }

    private void testContentProviderCRUD() {
        // 1. Insert ένα test φάρμακο
        ContentValues values = new ContentValues();
        values.put("short_name", "TestMed");
        values.put("description", "Test description");
        values.put("start_date", "2025-01-01");
        values.put("end_date", "2025-12-31");
        values.put("time_term_id", 7);
        values.put("doctor_name", "Dr. Test");
        values.put("doctor_location", "Athens");
        values.put("is_active", true);
        values.put("has_received_today", false);

        Uri insertedUri = getContentResolver().insert(RxProvider.CONTENT_URI, values);
        toast("Inserted: " + insertedUri);

        // 2. Query όλα τα φάρμακα
        Cursor cursor = getContentResolver().query(RxProvider.CONTENT_URI, null, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            StringBuilder sb = new StringBuilder();
            do {
                int uid = cursor.getInt(cursor.getColumnIndexOrThrow("uid"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("short_name"));
                sb.append("[").append(uid).append("] ").append(name).append(" | ");
            } while (cursor.moveToNext());
            toast("All: " + sb);
            cursor.moveToFirst();

            // 3. Update το πρώτο (αν υπάρχει)
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("uid"));
            ContentValues updateVals = new ContentValues();
            updateVals.put("description", "Updated!");
            Uri itemUri = Uri.withAppendedPath(RxProvider.CONTENT_URI, String.valueOf(id));
            int updated = getContentResolver().update(itemUri, updateVals, null, null);
            toast("Updated rows: " + updated);

            // 4. Delete το πρώτο (αν υπάρχει)
            int deleted = getContentResolver().delete(itemUri, null, null);
            toast("Deleted rows: " + deleted);
        } else {
            toast("No rows in provider");
        }
        if (cursor != null) cursor.close();
    }

    private void showDeleteDialog() {
        View root = getLayoutInflater().inflate(R.layout.dialog_delete_drug, null, false);

        EditText inputUid = root.findViewById(R.id.inputUid);
        Button btnDelete  = root.findViewById(R.id.btnDelete);
        TextView btnCancel = root.findViewById(R.id.btnCancel);

        AlertDialog dlg = new AlertDialog.Builder(this)
                .setView(root)
                .setCancelable(true)
                .create();

        btnDelete.setOnClickListener(v -> {
            String s = inputUid.getText() == null ? "" : inputUid.getText().toString().trim();
            if (s.isEmpty()) { toast("Enter an ID"); return; }
            int id;
            try { id = Integer.parseInt(s); }
            catch (NumberFormatException e) { toast("Invalid ID"); return; }

            vm.deleteByUid(id, rows -> runOnUiThread(() -> {
                toast(rows > 0 ? "Deleted (" + rows + ")" : "ID not found");
                dlg.dismiss();
            }));
        });

        btnCancel.setOnClickListener(v -> dlg.dismiss());
        dlg.show();
    }

    private static long minutesUntilNext(int hh, int mm){
        Calendar now = Calendar.getInstance();
        Calendar next = (Calendar) now.clone();
        next.set(Calendar.HOUR_OF_DAY, hh);
        next.set(Calendar.MINUTE, mm);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        if (!next.after(now)) next.add(Calendar.DAY_OF_YEAR, 1);
        long diffMs = next.getTimeInMillis() - now.getTimeInMillis();
        return TimeUnit.MILLISECONDS.toMinutes(diffMs);
    }

    private void showExportDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Export active medications")
                .setItems(new CharSequence[]{"Export TXT","Export HTML"}, (d, which) -> {
                    try {
                        java.util.List<com.example.uniproject.data.PrescriptionDrugEntity> list =
                                vm.activeDrugs.getValue() == null ? java.util.Collections.emptyList() : vm.activeDrugs.getValue();
                        if (list.isEmpty()) { toast("Nothing to export"); return; }

                        Uri uri;
                        if (which == 0) uri = ExportUtils.exportTxt(this, list);
                        else            uri = ExportUtils.exportHtml(this, list);

                        toast("Saved to Downloads");
                    } catch (Exception e) {
                        toast("Export failed: " + e.getMessage());
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void toast(String m) {
        Toast.makeText(this, m, Toast.LENGTH_SHORT).show();
    }
}