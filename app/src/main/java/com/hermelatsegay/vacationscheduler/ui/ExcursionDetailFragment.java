package com.hermelatsegay.vacationscheduler.ui;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.hermelatsegay.vacationscheduler.R;
import com.hermelatsegay.vacationscheduler.AlertReceiver;
import com.hermelatsegay.vacationscheduler.data.Excursion;
import com.hermelatsegay.vacationscheduler.data.Vacation;
import com.hermelatsegay.vacationscheduler.vm.VacationViewModel;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ExcursionDetailFragment extends Fragment {

    private static final String ARG_VACATION_ID = "vacationId";
    private static final String ARG_EXCURSION_ID = "excursionId";

    private static final SimpleDateFormat SDF = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
    static { SDF.setLenient(false); }

    public static ExcursionDetailFragment newInstance(int vacationId, int excursionId) {
        Bundle b = new Bundle();
        b.putInt(ARG_VACATION_ID, vacationId);
        b.putInt(ARG_EXCURSION_ID, excursionId);
        ExcursionDetailFragment f = new ExcursionDetailFragment();
        f.setArguments(b);
        return f;
    }

    private VacationViewModel vm;
    private EditText etTitle, etDate;
    private Excursion current = new Excursion();

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_excursion_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);

        vm = new ViewModelProvider(requireActivity()).get(VacationViewModel.class);
        etTitle = v.findViewById(R.id.etTitle);
        etDate  = v.findViewById(R.id.etDate);

        int vacationId  = (getArguments() != null) ? getArguments().getInt(ARG_VACATION_ID, 0) : 0;
        int excursionId = (getArguments() != null) ? getArguments().getInt(ARG_EXCURSION_ID, 0) : 0;

        current.vacationId = vacationId;

        if (excursionId != 0) {
            vm.getExcursionsByVacation(vacationId).observe(getViewLifecycleOwner(), list -> {
                for (Excursion e : list) {
                    if (e.excursionId == excursionId) {
                        current = e;
                        bind();
                        return;
                    }
                }
            });
        } else {
            bind();
        }

        v.findViewById(R.id.btnSave).setOnClickListener(btn -> save());
        v.findViewById(R.id.btnDelete).setOnClickListener(btn -> delete());
        v.findViewById(R.id.btnSetAlert).setOnClickListener(btn -> setAlert());
    }

    private void bind() {
        etTitle.setText(current.title == null ? "" : current.title);
        etDate.setText(current.date == null ? "" : current.date);
    }

    private void save() {
        String title  = etTitle.getText().toString().trim();
        String dateStr = etDate.getText().toString().trim();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(dateStr)) {
            Toast.makeText(requireContext(), "Title and date are required.", Toast.LENGTH_SHORT).show();
            return;
        }

        // B5c: Strict format MM/dd/yyyy
        String mmddyyyy = "^(0[1-9]|1[0-2])/(0[1-9]|[12][0-9]|3[01])/\\d{4}$";
        if (!dateStr.matches(mmddyyyy)) {
            Toast.makeText(requireContext(), "Use MM/dd/yyyy (e.g., 04/09/2025)", Toast.LENGTH_LONG).show();
            return;
        }

        Date excursionDate;
        try {
            excursionDate = SDF.parse(dateStr);
            if (excursionDate == null) throw new ParseException("null", 0);
            dateStr = SDF.format(excursionDate); // normalize
        } catch (ParseException e) {
            Toast.makeText(requireContext(), "Invalid date entered.", Toast.LENGTH_LONG).show();
            return;
        }

        // B5e: Validate the excursion date falls within the associated vacation
        Vacation parent = vm.getVacationSync(current.vacationId);
        if (parent == null || TextUtils.isEmpty(parent.startDate) || TextUtils.isEmpty(parent.endDate)) {
            Toast.makeText(requireContext(), "Parent vacation dates missing.", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            Date start = SDF.parse(parent.startDate);
            Date end   = SDF.parse(parent.endDate);
            if (start == null || end == null || excursionDate.before(start) || excursionDate.after(end)) {
                Toast.makeText(requireContext(),
                        "Excursion date must be between " + parent.startDate + " and " + parent.endDate,
                        Toast.LENGTH_LONG).show();
                return;
            }
        } catch (ParseException e) {
            Toast.makeText(requireContext(), "Vacation dates are invalid.", Toast.LENGTH_LONG).show();
            return;
        }

        // Persist
        current.title = title;
        current.date  = dateStr;
        if (current.excursionId == 0) {
            vm.insertExcursion(current);
        } else {
            vm.updateExcursion(current);
        }
        requireActivity().onBackPressed();
    }

    private void delete() {
        if (current.excursionId == 0) {
            requireActivity().onBackPressed();
            return;
        }
        vm.deleteExcursion(current);
        requireActivity().onBackPressed();
    }

    // B5d: Alert on excursion date
    private void setAlert() {
        String title = etTitle.getText().toString().trim();
        String dateStr = etDate.getText().toString().trim();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(dateStr)) {
            Toast.makeText(requireContext(), "Enter title and date first.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Date parsed = SDF.parse(dateStr);
            if (parsed == null) throw new ParseException("null", 0);

            Calendar cal = Calendar.getInstance();
            cal.setTime(parsed);
            long triggerTime = cal.getTimeInMillis();

            Intent intent = new Intent(requireContext(), AlertReceiver.class);
            intent.putExtra("title", "Excursion Reminder: " + title);
            intent.putExtra("message", "Your excursion is today!");

            PendingIntent pi = PendingIntent.getBroadcast(
                    requireContext(),
                    (int) System.currentTimeMillis(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager am = (AlarmManager) requireContext().getSystemService(Context.ALARM_SERVICE);
            if (am != null) {
                am.set(AlarmManager.RTC_WAKEUP, triggerTime, pi);
                Toast.makeText(requireContext(), "Alert set for " + dateStr, Toast.LENGTH_LONG).show();
            }
        } catch (ParseException e) {
            Toast.makeText(requireContext(), "Invalid date format.", Toast.LENGTH_SHORT).show();
        }
    }
}
