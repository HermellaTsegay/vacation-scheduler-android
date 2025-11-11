package com.hermelatsegay.vacationscheduler.ui;

import android.view.*; import android.widget.TextView;
import androidx.annotation.NonNull; import androidx.recyclerview.widget.RecyclerView;
import com.hermelatsegay.vacationscheduler.R;
import com.hermelatsegay.vacationscheduler.data.Excursion;
import java.util.*;

public class ExcursionAdapter extends RecyclerView.Adapter<ExcursionAdapter.VH> {
    public interface OnClick { void onClick(Excursion e); }
    private final List<Excursion> data = new ArrayList<>();
    private final OnClick onClick;
    public ExcursionAdapter(OnClick onClick){ this.onClick = onClick; }

    public void submit(List<Excursion> list){
        data.clear(); if (list!=null) data.addAll(list); notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder{
        TextView title, date;
        VH(View v){ super(v); title=v.findViewById(R.id.title); date=v.findViewById(R.id.date); }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int vType){
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_excursion, p, false));
    }

    @Override public void onBindViewHolder(@NonNull VH h, int i){
        Excursion e = data.get(i);
        h.title.setText(e.title);
        h.date.setText(e.date);
        h.itemView.setOnClickListener(v -> onClick.onClick(e));
    }

    @Override public int getItemCount(){ return data.size(); }
}
