package com.hermelatsegay.vacationscheduler.ui;

import android.view.*; import android.widget.TextView;
import androidx.annotation.NonNull; import androidx.recyclerview.widget.RecyclerView;
import com.hermelatsegay.vacationscheduler.R;
import com.hermelatsegay.vacationscheduler.data.Vacation;
import java.util.*;

public class VacationAdapter extends RecyclerView.Adapter<VacationAdapter.VH> {
    public interface OnClick { void onClick(Vacation v); }
    private final OnClick onClick; private final List<Vacation> data = new ArrayList<>();
    public VacationAdapter(OnClick c){ onClick=c; }
    public void submit(List<Vacation> list){ data.clear(); if(list!=null) data.addAll(list); notifyDataSetChanged(); }

    static class VH extends RecyclerView.ViewHolder{
        TextView title, dates, hotel;
        VH(@NonNull View v){ super(v); title=v.findViewById(R.id.title); dates=v.findViewById(R.id.dates); hotel=v.findViewById(R.id.hotel); }
    }

    @NonNull public VH onCreateViewHolder(@NonNull ViewGroup p,int vt){
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_vacation,p,false));
    }

    public void onBindViewHolder(@NonNull VH h,int i){
        Vacation v = data.get(i);
        h.title.setText(v.title);
        h.hotel.setText(v.hotel);
        h.dates.setText(v.startDate + " - " + v.endDate);
        h.itemView.setOnClickListener(view -> onClick.onClick(v));
    }

    public int getItemCount(){ return data.size(); }
}
