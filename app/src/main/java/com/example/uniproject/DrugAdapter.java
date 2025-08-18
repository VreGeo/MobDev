package com.example.uniproject;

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

    DrugAdapter() {
        super(DIFF);
    }

    @NonNull
    @Override
    public DrugVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_drug, parent, false);
        return new DrugVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull DrugVH holder, int position) {
        holder.bind(getItem(position));
    }

    static class DrugVH extends RecyclerView.ViewHolder {
        private final TextView title;
        private final TextView subtitle;

        DrugVH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            subtitle = itemView.findViewById(R.id.subtitle);
        }

        void bind(PrescriptionDrugEntity item) {
            title.setText("#" + item.uid + " · " + item.shortName);
            subtitle.setText(itemView.getContext().getString(R.string.row_subtitle_format, item.timeTermId));
            itemView.setOnClickListener(v -> {
                Intent i = new Intent(itemView.getContext(), DrugDetailActivity.class);
                i.putExtra("uid", item.uid);
                itemView.getContext().startActivity(i);
            });
        }
    }

    private static final DiffUtil.ItemCallback<PrescriptionDrugEntity> DIFF =
            new DiffUtil.ItemCallback<PrescriptionDrugEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull PrescriptionDrugEntity o, @NonNull PrescriptionDrugEntity n) {
                    return o.uid == n.uid;
                }

                @Override
                public boolean areContentsTheSame(@NonNull PrescriptionDrugEntity o, @NonNull PrescriptionDrugEntity n) {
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
