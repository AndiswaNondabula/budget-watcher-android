package com.example.budgetwatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.DecimalFormat;
import java.util.List;

import Model.AggregationItem;


public class AggregationAdapter extends RecyclerView.Adapter<AggregationAdapter.AggVH> {

    public interface OnItemClick { void onClick(int position); }
    private final List<AggregationItem> data;
    private final OnItemClick onItemClick;
    private final DecimalFormat money = new DecimalFormat("#,##0.00");


    public AggregationAdapter(List<AggregationItem> data, OnItemClick onItemClick) {

        this.data = data; this.onItemClick = onItemClick;

    }

    @NonNull @Override
    public AggVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new AggVH(v);

    }


    @Override
    public void onBindViewHolder(@NonNull AggVH h, int pos) {
        AggregationItem it = data.get(pos);
        h.title.setText((it.key == null ? "" : it.key) + " (" + it.count + ")");
        String amt = it.total == null ? "R0.00" : "R" + money.format(it.total);
        h.subtitle.setText(amt);
        h.itemView.setOnClickListener(v -> { if (onItemClick != null) onItemClick.onClick(pos); });

    }

    @Override
    public int getItemCount() { return data.size(); }

    static class AggVH extends RecyclerView.ViewHolder {
        TextView title, subtitle;

        AggVH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(android.R.id.text1);
            subtitle = itemView.findViewById(android.R.id.text2);
        }

    }

}