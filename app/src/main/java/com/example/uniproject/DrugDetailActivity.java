package com.example.uniproject;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.uniproject.ui.RxViewModel;

public class DrugDetailActivity extends AppCompatActivity {
    private RxViewModel vm;
    private int uid;

    @Override protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drug_detail);
        vm = new ViewModelProvider(this).get(RxViewModel.class);
        uid = getIntent().getIntExtra("uid",-1);
        if(uid<=0){ finish(); return; }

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

        vm.drug(uid).observe(this, d -> {
            if(d==null) return;
            tTitle.setText("#"+d.uid+" · "+d.shortName);
            tDesc.setText(d.description==null? "-" : d.description);
            tDates.setText(d.startDate+" → "+d.endDate);
            tTime.setText("timeTermId: "+d.timeTermId);
            tDoc.setText(d.doctorName==null? "-" : d.doctorName);
            tLoc.setText(d.doctorLocation==null? "-" : d.doctorLocation);
            tLast.setText(d.lastDateReceived==null? "-" : d.lastDateReceived);
            tToday.setText(d.hasReceivedToday? "Ναι" : "Όχι");
            bMaps.setEnabled(d.doctorLocation!=null && !d.doctorLocation.trim().isEmpty());
            bMaps.setOnClickListener(v -> openMaps(d.doctorLocation));
        });

        bRecv.setOnClickListener(v ->
                vm.receivedToday(uid, rows ->
                        runOnUiThread(() -> Toast.makeText(this,"Ενημερώθηκαν: "+rows,Toast.LENGTH_SHORT).show()))
        );
    }

    private void openMaps(String address){
        Uri uri = Uri.parse("geo:0,0?q="+Uri.encode(address));
        Intent i = new Intent(Intent.ACTION_VIEW, uri);
        i.setPackage("com.google.android.apps.maps");
        startActivity(i);
    }
}
