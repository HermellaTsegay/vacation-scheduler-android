package com.hermelatsegay.vacationscheduler.ui;

import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.hermelatsegay.vacationscheduler.R;
import com.hermelatsegay.vacationscheduler.data.Excursion;
import com.hermelatsegay.vacationscheduler.vm.ExcursionViewModel;

public class ExcursionListFragment extends Fragment {
    private static final String ARG_VAC_ID = "vacationId";

    public static ExcursionListFragment newInstance(int vacationId){
        Bundle b = new Bundle();
        b.putInt(ARG_VAC_ID, vacationId);
        ExcursionListFragment f = new ExcursionListFragment();
        f.setArguments(b);
        return f;
    }

    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s){
        return i.inflate(R.layout.fragment_excursion_list, c, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s){
        int vacationId = getArguments()!=null ? getArguments().getInt(ARG_VAC_ID) : 0;

        ExcursionViewModel vm = new ViewModelProvider(requireActivity()).get(ExcursionViewModel.class);

        RecyclerView rv = v.findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        ExcursionAdapter ad = new ExcursionAdapter(e -> openDetail(vacationId, e.excursionId));
        rv.setAdapter(ad);

        vm.getExcursions(vacationId).observe(getViewLifecycleOwner(), ad::submit);

        ((FloatingActionButton) v.findViewById(R.id.fabAdd))
                .setOnClickListener(x -> openDetail(vacationId, 0));
    }

    private void openDetail(int vacationId, int excursionId){
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container_view,
                        ExcursionDetailFragment.newInstance(vacationId, excursionId))
                .addToBackStack(null).commit();
    }
}
