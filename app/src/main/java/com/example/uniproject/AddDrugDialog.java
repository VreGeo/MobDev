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

import com.example.uniproject.data.TimeTermEntity;
import com.example.uniproject.ui.RxViewModel;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddDrugDialog {

    public static void show(Context ctx, RxViewModel vm) {
        View root = LayoutInflater.from(ctx).inflate(R.layout.dialog_add_drug, null, false);

        EditText inputShortName = root.findViewById(R.id.inputShortName);
        EditText inputDescription = root.findViewById(R.id.inputDescription);
        EditText inputDoctorName = root.findViewById(R.id.inputDoctorName);
        EditText inputDoctorLocation = root.findViewById(R.id.inputDoctorLocation);
        Spinner spinnerTimeTerm = root.findViewById(R.id.spinnerTimeTerm);
        Button btnPickStart = root.findViewById(R.id.btnPickStart);
        Button btnPickEnd = root.findViewById(R.id.btnPickEnd);
        TextView txtStart = root.findViewById(R.id.txtStart);
        TextView txtEnd = root.findViewById(R.id.txtEnd);

        // κάνε final την λίστα για χρήση σε lambda
        List<TimeTermEntity> termsTmp = vm.timeTerms.getValue();
        if (termsTmp == null) termsTmp = new ArrayList<>();
        final List<TimeTermEntity> terms = termsTmp;

        List<String> items = new ArrayList<>();
        for (TimeTermEntity t : terms) items.add(t.id + " · " + t.name);
        spinnerTimeTerm.setAdapter(new ArrayAdapter<>(ctx, android.R.layout.simple_spinner_dropdown_item, items));

        final String[] startIso = { isoToday() };
        final String[] endIso = { isoToday() };
        txtStart.setText(startIso[0]);
        txtEnd.setText(endIso[0]);

        btnPickStart.setOnClickListener(v -> pickDateIso(ctx, s -> { startIso[0] = s; txtStart.setText(s); }));
        btnPickEnd.setOnClickListener(v -> pickDateIso(ctx, s -> { endIso[0] = s; txtEnd.setText(s); }));

        new AlertDialog.Builder(ctx)
                .setTitle("Νέα συνταγή")
                .setView(root)
                .setPositiveButton("Αποθήκευση", (dialog, which) -> {
                    try {
                        int sel = spinnerTimeTerm.getSelectedItemPosition();
                        if (sel < 0 || sel >= terms.size()) {
                            Toast.makeText(ctx, "Διάλεξε Time Term", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        int termId = terms.get(sel).id;

                        vm.addDrug(
                                inputShortName.getText().toString(),
                                inputDescription.getText().toString(),
                                startIso[0],
                                endIso[0],
                                termId,
                                inputDoctorName.getText().toString(),
                                inputDoctorLocation.getText().toString()
                        );
                        Toast.makeText(ctx, "Αποθηκεύτηκε", Toast.LENGTH_SHORT).show();
                    } catch (IllegalArgumentException e) {
                        Toast.makeText(ctx, e.getMessage() == null ? "Σφάλμα" : e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Άκυρο", null)
                .show();
    }

    private interface StringTarget { void set(String s); }

    private static void pickDateIso(Context ctx, StringTarget target) {
        Calendar now = Calendar.getInstance();
        new DatePickerDialog(ctx, (view, y, m, d) ->
                target.set(String.format(Locale.US, "%04d-%02d-%02d", y, (m + 1), d)),
                now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private static String isoToday() {
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
        return f.format(new java.util.Date());
    }
}