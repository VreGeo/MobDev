package com.example.uniproject.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.uniproject.R;
import com.example.uniproject.data.TimeTermStatus;
import com.example.uniproject.data.entity.PrescriptionDrugEntity;
import java.util.Objects;

public class DrugAdapter extends ListAdapter<PrescriptionDrugEntity, DrugAdapter.DrugVH> {

    // Constructor:
    public DrugAdapter() { super(DIFF); }

    //METHODS:
    // ---> onCreateViewHolder: Inflates row layout and creates ViewHolder
    @NonNull
    @Override public DrugVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_drug, parent, false);
        return new DrugVH(v);
    }

    // ---> onBindViewHolder: Binds data to row
    @Override public void onBindViewHolder(@NonNull DrugVH holder, int position) {
        holder.bind(getItem(position));
    }

    // --- ViewHolder for a single drug row ---
    public static class DrugVH extends RecyclerView.ViewHolder {
        //FIELDS:
        private final TextView idPill;
        private final TextView title;
        private final TextView pillSchedule;
        private final TextView dates;
        private final TextView subtitle;

        // Constructor:
        DrugVH(@NonNull View itemView) {
            super(itemView);
            idPill       = itemView.findViewById(R.id.idPill);
            title        = itemView.findViewById(R.id.title);
            pillSchedule = itemView.findViewById(R.id.pillSchedule);
            dates        = itemView.findViewById(R.id.dates);
            subtitle     = itemView.findViewById(R.id.subtitle);
        }

        // METHOD:
        // ---> bind: Populates row fields and handles click
        @SuppressLint("SetTextI18n")
        void bind(PrescriptionDrugEntity item) {
            idPill.setText("ID: " + item.uid);
            title.setText(item.short_name == null || item.short_name.isEmpty() ? "Medication Name" : item.short_name);
            pillSchedule.setText(TimeTermStatus.values()[item.time_term_id - 1].name());
            dates.setText(item.start_date + " → " + item.end_date);

            if (subtitle != null) {
                subtitle.setText(item.doctor_name == null ? "" : item.doctor_name);
            }
            // Row click: opens DrugDetailActivity for this drug
            itemView.setOnClickListener(v -> {
                Context c = itemView.getContext();
                Intent i = new Intent(c, DrugDetailActivity.class);
                i.putExtra("uid", item.uid);
                c.startActivity(i);
            });
        }
    }

    // --- DiffUtil for efficient list updates ---
    private static final DiffUtil.ItemCallback<PrescriptionDrugEntity> DIFF =
            new DiffUtil.ItemCallback<>() {
                // Checks if two items represent the same drug (same uid)
                @Override
                public boolean areItemsTheSame(@NonNull PrescriptionDrugEntity o, @NonNull PrescriptionDrugEntity n) {
                    return o.uid == n.uid;
                }
                // Checks if content of two items is the same
                @Override
                public boolean areContentsTheSame(@NonNull PrescriptionDrugEntity o, @NonNull PrescriptionDrugEntity n) {
                    return o.uid == n.uid &&
                            Objects.equals(o.short_name, n.short_name) &&
                            Objects.equals(o.description, n.description) &&
                            Objects.equals(o.start_date, n.start_date) &&
                            Objects.equals(o.end_date, n.end_date) &&
                            o.time_term_id == n.time_term_id &&
                            Objects.equals(o.doctor_name, n.doctor_name) &&
                            Objects.equals(o.doctor_location, n.doctor_location) &&
                            o.is_active == n.is_active &&
                            Objects.equals(o.last_date_received, n.last_date_received) &&
                            o.has_received_today == n.has_received_today;
                }
            };
}