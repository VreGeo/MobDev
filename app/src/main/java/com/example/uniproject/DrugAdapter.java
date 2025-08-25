package com.example.uniproject;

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

import com.example.uniproject.data.PrescriptionDrugEntity;

import java.util.Objects;

class DrugAdapter extends ListAdapter<PrescriptionDrugEntity, DrugAdapter.DrugVH> {

    DrugAdapter() { super(DIFF); }

    @NonNull
    @Override public DrugVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_drug, parent, false);
        return new DrugVH(v);
    }

    @Override public void onBindViewHolder(@NonNull DrugVH holder, int position) {
        holder.bind(getItem(position));
    }

    static class DrugVH extends RecyclerView.ViewHolder {
        private final TextView idPill;       // "ID: 2"
        private final TextView title;        // Medication name μόνο
        private final TextView pillSchedule; // label pill (Schedule)
        private final TextView dates;        // 2025-12-8 → 2026-1-8
        private final TextView subtitle;     // optional (π.χ. doctor)

        DrugVH(@NonNull View itemView) {
            super(itemView);
            idPill       = itemView.findViewById(R.id.idPill);
            title        = itemView.findViewById(R.id.title);
            pillSchedule = itemView.findViewById(R.id.pillSchedule);
            dates        = itemView.findViewById(R.id.dates);
            subtitle     = itemView.findViewById(R.id.subtitle); // αν δεν υπάρχει στο layout, αφαίρεσέ το
        }

        void bind(PrescriptionDrugEntity item) {
            idPill.setText("ID: " + item.uid);
            title.setText(item.short_name == null || item.short_name.isEmpty() ? "Medication Name" : item.short_name);
            pillSchedule.setText(TimeTermLabels.name(item.time_term_id));
            dates.setText(item.start_date + " \u2192 " + item.end_date);

            if (subtitle != null) {
                subtitle.setText(item.doctor_name == null ? "" : item.doctor_name);
            }

            itemView.setOnClickListener(v -> {
                Context c = itemView.getContext();
                Intent i = new Intent(c, DrugDetailActivity.class);
                i.putExtra("uid", item.uid);
                c.startActivity(i);
            });
        }
    }

    private static final DiffUtil.ItemCallback<PrescriptionDrugEntity> DIFF =
            new DiffUtil.ItemCallback<PrescriptionDrugEntity>() {
                @Override public boolean areItemsTheSame(@NonNull PrescriptionDrugEntity o, @NonNull PrescriptionDrugEntity n) {
                    return o.uid == n.uid;
                }
                @Override public boolean areContentsTheSame(@NonNull PrescriptionDrugEntity o, @NonNull PrescriptionDrugEntity n) {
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