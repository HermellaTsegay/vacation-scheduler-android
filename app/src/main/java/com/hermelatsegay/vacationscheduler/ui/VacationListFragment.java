package com.hermelatsegay.vacationscheduler.ui;

import android.os.Bundle; import android.view.*;
import androidx.annotation.*; import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager; import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.hermelatsegay.vacationscheduler.R;
import com.hermelatsegay.vacationscheduler.data.Vacation;
import com.hermelatsegay.vacationscheduler.vm.VacationViewModel;

public class VacationListFragment extends Fragment {
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s){
        return i.inflate(R.layout.fragment_vacation_list, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s){
        VacationViewModel vm = new ViewModelProvider(requireActivity()).get(VacationViewModel.class);
        RecyclerView rv = v.findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        VacationAdapter ad = new VacationAdapter(this::openDetail);
        rv.setAdapter(ad);
        vm.getVacations().observe(getViewLifecycleOwner(), ad::submit);
        ((FloatingActionButton) v.findViewById(R.id.fabAdd)).setOnClickListener(x -> openDetail(new Vacation()));
    }
    private void openDetail(Vacation vac){
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container_view, VacationDetailFragment.newInstance(vac.vacationId))
                .addToBackStack(null).commit();
    }
}
