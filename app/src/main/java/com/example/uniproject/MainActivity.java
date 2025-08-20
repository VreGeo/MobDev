package com.example.uniproject;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import java.util.Collections;
import java.util.List;
import com.example.uniproject.data.PrescriptionDrugEntity;
import com.example.uniproject.ui.RxViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.Calendar;
import java.util.concurrent.TimeUnit;
public class MainActivity extends AppCompatActivity {
    private RxViewModel vm;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        vm = new ViewModelProvider(this).get(RxViewModel.class);

        RecyclerView recycler = findViewById(R.id.recycler);
        DrugAdapter adapter = new DrugAdapter();
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);
        vm.activeDrugs.observe(this, adapter::submitList);
        FloatingActionButton fabAdd = findViewById(R.id.fab_add);
        FloatingActionButton fabDelete = findViewById(R.id.fab_delete);


        fabAdd.setOnClickListener(v -> {
            AddDrugDialog.show(this, vm);
        });

        fabDelete.setOnClickListener(v -> showDeleteDialog());
    }

    private void showDeleteDialog() { }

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

    @Override public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_actions, menu);
        return true;
    }

    @Override public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        List<PrescriptionDrugEntity> list =
                vm.activeDrugs.getValue() == null ? Collections.emptyList() : vm.activeDrugs.getValue();

        if (list.isEmpty()) {
            toast("Nothing to export");
            return true;
        }

        try {
            if (id == R.id.action_export_txt) {
                ExportUtils.exportTxt(this, list);
                toast("Saved TXT to Downloads");
                return true;
            }
            if (id == R.id.action_export_html) {
                ExportUtils.exportHtml(this, list);
                toast("Saved HTML to Downloads");
                return true;
            }
        } catch (Exception e) {
            toast("Export failed: " + e.getMessage());
        }
        return super.onOptionsItemSelected(item);
    }

    private void toast(String m) {
        Toast.makeText(this, m, Toast.LENGTH_SHORT).show();
    }
}