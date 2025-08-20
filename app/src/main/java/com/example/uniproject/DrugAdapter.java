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
            title.setText(item.shortName == null || item.shortName.isEmpty() ? "Medication Name" : item.shortName);
            pillSchedule.setText(TimeTermLabels.name(item.timeTermId));
            dates.setText(item.startDate + " \u2192 " + item.endDate);

            if (subtitle != null) {
                subtitle.setText(item.doctorName == null ? "" : item.doctorName);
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
                            Objects.equals(o.shortName, n.shortName) &&
                            Objects.equals(o.description, n.description) &&
                            Objects.equals(o.startDate, n.startDate) &&
                            Objects.equals(o.endDate, n.endDate) &&
                            o.timeTermId == n.timeTermId &&
                            Objects.equals(o.doctorName, n.doctorName) &&
                            Objects.equals(o.doctorLocation, n.doctorLocation) &&
                            o.isActive == n.isActive &&
                            Objects.equals(o.lastDateReceived, n.lastDateReceived) &&
                            o.hasReceivedToday == n.hasReceivedToday;
                }
            };
}