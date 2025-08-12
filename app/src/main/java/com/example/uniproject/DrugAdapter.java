package com.example.uniproject;

import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.*;
import com.example.uniproject.data.PrescriptionDrugEntity;

class DrugAdapter extends ListAdapter<PrescriptionDrugEntity, DrugAdapter.DrugVH> {
    interface OnClick { void onClick(PrescriptionDrugEntity item); }
    private final OnClick onClick;
    protected DrugAdapter(OnClick onClick) { super(DIFF); this.onClick = onClick; }

    @NonNull @Override public DrugVH onCreateViewHolder(@NonNull ViewGroup parent, int vt) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_drug, parent, false);
        return new DrugVH(v, onClick);
    }
    @Override public void onBindViewHolder(@NonNull DrugVH h, int pos) { h.bind(getItem(pos)); }

    static class DrugVH extends RecyclerView.ViewHolder {
        private final TextView title, subtitle; private final OnClick onClick;
        DrugVH(@NonNull View itemView, OnClick onClick) { super(itemView);
            this.onClick = onClick; title = itemView.findViewById(R.id.title); subtitle = itemView.findViewById(R.id.subtitle); }
        void bind(PrescriptionDrugEntity item) {
            title.setText("#" + item.uid + " · " + item.shortName);
            subtitle.setText(itemView.getContext().getString(R.string.row_subtitle_format, item.timeTermId));
            itemView.setOnClickListener(v -> onClick.onClick(item));
        }
    }
    private static final DiffUtil.ItemCallback<PrescriptionDrugEntity> DIFF = new DiffUtil.ItemCallback<>() {
        @Override public boolean areItemsTheSame(@NonNull PrescriptionDrugEntity o, @NonNull PrescriptionDrugEntity n){ return o.uid==n.uid; }
        @Override public boolean areContentsTheSame(@NonNull PrescriptionDrugEntity o, @NonNull PrescriptionDrugEntity n){ return o.equals(n); }
    };
}
