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
import com.hermelatsegay.vacationscheduler.data.Vacation;
import com.hermelatsegay.vacationscheduler.vm.VacationViewModel;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class VacationDetailFragment extends Fragment {
    private static final String ARG_ID = "id";
    private static final SimpleDateFormat SDF = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
    static { SDF.setLenient(false); }

    public static VacationDetailFragment newInstance(int id) {
        Bundle b = new Bundle();
        b.putInt(ARG_ID, id);
        VacationDetailFragment f = new VacationDetailFragment();
        f.setArguments(b);
        return f;
    }

    private VacationViewModel vm;
    private Vacation current = new Vacation();
    private EditText etTitle, etHotel, etStart, etEnd;

    @Override
    public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_vacation_detail, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        vm = new ViewModelProvider(requireActivity()).get(VacationViewModel.class);
        etTitle = v.findViewById(R.id.etTitle);
        etHotel = v.findViewById(R.id.etHotel);
        etStart = v.findViewById(R.id.etStart);
        etEnd   = v.findViewById(R.id.etEnd);

        int id = getArguments() != null ? getArguments().getInt(ARG_ID, 0) : 0;
        vm.getVacations().observe(getViewLifecycleOwner(), list -> {
            if (id != 0) {
                for (Vacation x : list) {
                    if (x.vacationId == id) {
                        current = x;
                        bind();
                        return;
                    }
                }
            }
        });
        if (id == 0) bind();

        v.findViewById(R.id.btnSave).setOnClickListener(btn -> save());
        v.findViewById(R.id.btnDelete).setOnClickListener(btn -> delete());
        v.findViewById(R.id.btnShare).setOnClickListener(btn -> shareVacation()); // B3f

        View manageBtn = v.findViewById(R.id.btnManageExcursions);
        if (manageBtn != null) {
            manageBtn.setOnClickListener(btn -> {
                if (current.vacationId == 0) {
                    Toast.makeText(requireContext(),
                            "Save vacation first, then manage excursions.",
                            Toast.LENGTH_LONG).show();
                    return;
                }
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container_view,
                                ExcursionListFragment.newInstance(current.vacationId))
                        .addToBackStack(null)
                        .commit();
            });
        }
    }

    private void bind() {
        etTitle.setText(current.title);
        etHotel.setText(current.hotel);
        etStart.setText(current.startDate);
        etEnd.setText(current.endDate);
    }

    private void save() {
        current.title = etTitle.getText().toString().trim();
        current.hotel = etHotel.getText().toString().trim();
        String sStart = etStart.getText().toString().trim();
        String sEnd   = etEnd.getText().toString().trim();

        if (TextUtils.isEmpty(current.title) || TextUtils.isEmpty(current.hotel)
                || TextUtils.isEmpty(sStart) || TextUtils.isEmpty(sEnd)) {
            Toast.makeText(requireContext(), "All fields are required.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Date dStart = SDF.parse(sStart);
            Date dEnd   = SDF.parse(sEnd);
            if (!dEnd.after(dStart)) {
                Toast.makeText(requireContext(), "End date must be after start date.", Toast.LENGTH_LONG).show();
                return;
            }
            // normalize strings
            current.startDate = SDF.format(dStart);
            current.endDate   = SDF.format(dEnd);

            // B3e: schedule alerts on start/end
            scheduleAlert(current.startDate, "Vacation starts: " + current.title);
            scheduleAlert(current.endDate,   "Vacation ends: " + current.title);

        } catch (ParseException e) {
            Toast.makeText(requireContext(),
                    "Dates must be MM/dd/yyyy (e.g., 04/09/2025).",
                    Toast.LENGTH_LONG).show();
            return;
        }

        vm.save(current);
        requireActivity().onBackPressed();
    }

    private void delete() {
        if (current.vacationId == 0) {
            requireActivity().onBackPressed();
            return;
        }
        vm.delete(current, () -> requireActivity().runOnUiThread(() ->
                Toast.makeText(requireContext(),
                        "Cannot delete: excursions exist.", Toast.LENGTH_LONG).show()));
        requireActivity().onBackPressed();
    }

    // ===== B3e helper =====
    private void scheduleAlert(String dateStr, String message) {
        try {
            Date date = SDF.parse(dateStr);
            if (date == null) return;

            long triggerTime = date.getTime();
            // For quick testing, uncomment to fire in ~10s:
            // triggerTime = System.currentTimeMillis() + 10_000;

            Intent intent = new Intent(requireContext(),
                    com.hermelatsegay.vacationscheduler.AlertReceiver.class);
            intent.putExtra("message", message);

            PendingIntent pi = PendingIntent.getBroadcast(
                    requireContext(),
                    (int) System.currentTimeMillis(), // unique-ish code
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager am = (AlarmManager) requireContext().getSystemService(Context.ALARM_SERVICE);
            if (am != null) am.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pi);
        } catch (Exception ignored) {}
    }

    // ===== B3f helper =====
    private void shareVacation() {
        String subject = "Vacation Details: " + (current.title == null ? "" : current.title);
        String body = "Vacation: " + (current.title == null ? "" : current.title) + "\n"
                + "Hotel: " + (current.hotel == null ? "" : current.hotel) + "\n"
                + "Start Date: " + (current.startDate == null ? "" : current.startDate) + "\n"
                + "End Date: " + (current.endDate == null ? "" : current.endDate);

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, subject);
        intent.putExtra(Intent.EXTRA_TEXT, body);
        startActivity(Intent.createChooser(intent, "Share vacation via"));
    }
}
