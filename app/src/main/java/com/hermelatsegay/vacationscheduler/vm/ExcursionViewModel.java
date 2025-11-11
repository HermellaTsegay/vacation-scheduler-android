package com.hermelatsegay.vacationscheduler.vm;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.hermelatsegay.vacationscheduler.data.Excursion;
import com.hermelatsegay.vacationscheduler.data.VacationRepository;
import java.util.List;

public class ExcursionViewModel extends AndroidViewModel {
    private final VacationRepository repo;

    public ExcursionViewModel(@NonNull Application app) {
        super(app);
        repo = new VacationRepository(app);
    }

    public LiveData<List<Excursion>> getExcursions(int vacationId) {
        return repo.getExcursionsByVacation(vacationId);
    }

    public void save(Excursion e) {
        if (e.excursionId == 0) repo.insertExcursion(e);
        else repo.updateExcursion(e);
    }

    public void delete(Excursion e) {
        repo.deleteExcursion(e);
    }
}
