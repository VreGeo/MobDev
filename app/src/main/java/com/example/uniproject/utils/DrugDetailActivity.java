package com.example.uniproject.utils;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.uniproject.data.TimeTermStatus;
import com.example.uniproject.MainActivity;
import com.example.uniproject.R;
import com.example.uniproject.ui.RxViewModel;

public class DrugDetailActivity extends AppCompatActivity {
    private RxViewModel vm;
    private int uid;

    @SuppressLint("SetTextI18n")
    @Override protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        // Drug Detail Layout:
        setContentView(R.layout.activity_drug_detail);

        vm = new ViewModelProvider(this).get(RxViewModel.class);
        uid = getIntent().getIntExtra("uid",-1);
        if(uid<=0){ finish(); return; }
        // UI Components:
        TextView tTitle=findViewById(R.id.txtTitle);
        TextView tDesc=findViewById(R.id.txtDesc);
        TextView tDates=findViewById(R.id.txtDates);
        TextView tTime=findViewById(R.id.txtTimeTerm);
        TextView tDoc=findViewById(R.id.txtDoctor);
        TextView tLoc=findViewById(R.id.txtDoctorLoc);
        TextView tLast=findViewById(R.id.txtLast);
        TextView tToday=findViewById(R.id.txtToday);
        Button bRecv=findViewById(R.id.btnReceivedToday);
        Button bMaps=findViewById(R.id.btnOpenMaps);
        // Observe and display drug data
        vm.drug(uid).observe(this, d -> { if(d==null) return;
            tTitle.setText(d.short_name == null ? "Medication details" : d.short_name + " details");
            ((TextView) findViewById(R.id.txtUid)).setText(String.valueOf(d.uid));
            ((TextView) findViewById(R.id.txtMedName)).setText(d.short_name == null ? "-" : d.short_name);
            tDesc.setText(d.description==null? "-" : d.description);
            tDates.setText(d.start_date+" → "+d.end_date);
            tTime.setText(
                    TimeTermStatus.values()[d.time_term_id - 1]
                            .name()
                            .replace("_", " ")   // underscores to space
            );
            tDoc.setText(d.doctor_name==null? "-" : d.doctor_name);
            tLoc.setText(d.doctor_location==null? "-" : d.doctor_location);
            tLast.setText(d.last_date_received==null? "-" : d.last_date_received);
            tToday.setText(d.has_received_today? "Yes" : "No");
            bMaps.setEnabled(d.doctor_location!=null && !d.doctor_location.trim().isEmpty());
            bMaps.setOnClickListener(v -> openMaps(d.doctor_location)); });

        // Marks as received today and notifies user
        bRecv.setOnClickListener(v ->
                vm.receivedToday(uid, rows ->
                        runOnUiThread(() -> Toast.makeText(this,"Updated successfully: "+rows,Toast.LENGTH_SHORT).show()))
        );
        // Home button navigation:
        Button btnHome = findViewById(R.id.btnHome);
        btnHome.setOnClickListener(v -> {
            Intent i = new Intent(DrugDetailActivity.this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            finish();
        });
    }

    // Open doctor location in Google Maps
    private void openMaps(String address){
        Uri uri = Uri.parse("geo:0,0?q="+Uri.encode(address));
        Intent i = new Intent(Intent.ACTION_VIEW, uri);
        i.setPackage("com.google.android.apps.maps");
        startActivity(i);
    }
}