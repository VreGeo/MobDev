package com.example.uniproject;

import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.*;
import com.example.uniproject.ui.RxViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {
    private RxViewModel vm;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        vm = new ViewModelProvider(this).get(RxViewModel.class);

        RecyclerView recycler = findViewById(R.id.recycler);
        DrugAdapter adapter = new DrugAdapter(item ->
                Toast.makeText(this, "#" + item.uid + " · " + item.shortName, Toast.LENGTH_SHORT).show());
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);
        vm.activeDrugs.observe(this, adapter::submitList);

        FloatingActionButton fabAdd = findViewById(R.id.fab_add);
        FloatingActionButton fabDelete = findViewById(R.id.fab_delete);
        fabAdd.setOnClickListener(v -> AddDrugDialog.show(this, vm));
        fabDelete.setOnClickListener(v -> showDeleteDialog());
    }

    private void showDeleteDialog() {
        EditText input = new EditText(this);
        input.setHint("UID");
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        new AlertDialog.Builder(this)
                .setTitle("Διαγραφή κατά UID")
                .setView(input)
                .setPositiveButton("Διαγραφή", (d, w) -> {
                    try {
                        int uid = Integer.parseInt(input.getText().toString());
                        vm.deleteByUid(uid, rows -> runOnUiThread(() ->
                                new AlertDialog.Builder(this).setMessage("Γραμμές που επηρεάστηκαν: " + rows).setPositiveButton("OK", null).show()
                        ));
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Μη έγκυρο UID", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Άκυρο", null)
                .show();
    }
}
