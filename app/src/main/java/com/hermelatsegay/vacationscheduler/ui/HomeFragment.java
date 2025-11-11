package com.hermelatsegay.vacationscheduler.ui;

import android.os.Bundle;
import android.view.*;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.hermelatsegay.vacationscheduler.R;

public class HomeFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        return i.inflate(R.layout.fragment_home, c, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        Button viewVac = v.findViewById(R.id.btnViewVacations);
        Button addVac  = v.findViewById(R.id.btnAddVacation);

        viewVac.setOnClickListener(b ->
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container_view, new VacationListFragment())
                        .addToBackStack(null).commit()
        );

        addVac.setOnClickListener(b ->
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container_view,
                                com.hermelatsegay.vacationscheduler.ui.VacationDetailFragment.newInstance(0))
                        .addToBackStack(null).commit()
        );
    }
}
