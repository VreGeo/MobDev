package com.example.uniproject;

import android.app.DatePickerDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.LifecycleOwner;
import com.example.uniproject.data.AppDb;
import com.example.uniproject.data.TimeTermEntity;
import com.example.uniproject.ui.RxViewModel;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddDrugDialog {

    public static void show(Context ctx, RxViewModel vm) {
        View root = LayoutInflater.from(ctx).inflate(R.layout.dialog_add_drug, null, false);

        EditText input_short_name      = root.findViewById(R.id.input_short_name);
        EditText input_description    = root.findViewById(R.id.input_description);
        EditText input_doctor_name     = root.findViewById(R.id.input_doctor_name);
        EditText input_doctor_location = root.findViewById(R.id.input_doctor_location);
        Spinner  spinnerTimeTerm     = root.findViewById(R.id.spinnerTimeTerm);
        Button   btnPickStart        = root.findViewById(R.id.btnPickStart);
        Button   btnPickEnd          = root.findViewById(R.id.btnPickEnd);
        TextView txtStart            = root.findViewById(R.id.txtStart);
        TextView txtEnd              = root.findViewById(R.id.txtEnd);

        // --- Spinner data (ids + labels) ---
        final List<Integer> termIds = new ArrayList<>();
        final List<String>  termLabels = new ArrayList<>();
        final ArrayAdapter<String> adapter =
                new ArrayAdapter<>(ctx, android.R.layout.simple_spinner_dropdown_item, termLabels);
        spinnerTimeTerm.setAdapter(adapter);

        // 1) Άμεσο fallback για να μην είναι κενός ο spinner
        List<TimeTermEntity> initial = vm.timeTerms.getValue();
        if (initial == null || initial.isEmpty()) initial = AppDb.defaultTimeTerms();
        fillTerms(initial, termIds, termLabels, adapter);

        // 2) Live update όταν φορτώσει η Room
        if (ctx instanceof LifecycleOwner) {
            vm.timeTerms.observe((LifecycleOwner) ctx, list -> {
                if (list == null || list.isEmpty()) return;
                fillTerms(list, termIds, termLabels, adapter);
            });
        }

        // --- Ημερομηνίες (ISO) ---
        final String[] startIso = { isoToday() };
        final String[] endIso   = { isoToday() };
        txtStart.setText(startIso[0]);
        txtEnd.setText(endIso[0]);

        btnPickStart.setOnClickListener(v ->
                pickDateIso(ctx, s -> { startIso[0] = s; txtStart.setText(s); }));
        btnPickEnd.setOnClickListener(v ->
                pickDateIso(ctx, s -> { endIso[0] = s; txtEnd.setText(s); }));

        // --- Dialog ---
        new AlertDialog.Builder(ctx)
                .setTitle("New Medication")
                .setView(root)
                .setPositiveButton("Save", (dialog, which) -> {
                    try {
                        // Validation
                        String name = safe(input_short_name.getText());
                        if (name.isEmpty()) {
                            Toast.makeText(ctx, "Short name is required", Toast.LENGTH_LONG).show();
                            return;
                        }
                        int sel = spinnerTimeTerm.getSelectedItemPosition();
                        if (sel < 0 || sel >= termIds.size()) {
                            Toast.makeText(ctx, "Choose Time Term", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        int termId = termIds.get(sel);

                        vm.addDrug(
                                name,
                                safeOrNull(input_description.getText()),
                                startIso[0],
                                endIso[0],
                                termId,
                                safeOrNull(input_doctor_name.getText()),
                                safeOrNull(input_doctor_location.getText())
                        );
                        Toast.makeText(ctx, "Saved successfully", Toast.LENGTH_SHORT).show();
                    } catch (IllegalArgumentException e) {
                        Toast.makeText(ctx, e.getMessage() == null ? "Error" : e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // --- Helpers ---

    private interface StringTarget { void set(String s); }

    private static void pickDateIso(Context ctx, StringTarget target) {
        Calendar now = Calendar.getInstance();
        new DatePickerDialog(
                ctx,
                (view, y, m, d) -> target.set(String.format(Locale.US, "%04d-%02d-%02d", y, (m + 1), d)),
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private static String isoToday() {
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
        return f.format(new java.util.Date());
    }

    private static void fillTerms(List<TimeTermEntity> src,
                                  List<Integer> ids,
                                  List<String> labels,
                                  ArrayAdapter<String> adapter) {
        ids.clear();
        labels.clear();
        for (TimeTermEntity t : src) {
            ids.add(t.id);
            labels.add(t.id + " · " + String.valueOf(t.name));
        }
        adapter.notifyDataSetChanged();
    }

    private static String safe(CharSequence cs) {
        return cs == null ? "" : cs.toString().trim();
    }

    private static String safeOrNull(CharSequence cs) {
        String s = safe(cs);
        return s.isEmpty() ? null : s;
    }
}
