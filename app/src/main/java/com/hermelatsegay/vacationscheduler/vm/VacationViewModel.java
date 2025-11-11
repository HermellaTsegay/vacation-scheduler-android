package com.hermelatsegay.vacationscheduler.vm;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.hermelatsegay.vacationscheduler.data.Excursion;
import com.hermelatsegay.vacationscheduler.data.Vacation;
import com.hermelatsegay.vacationscheduler.data.VacationRepository;
import java.util.List;

public class VacationViewModel extends AndroidViewModel {
    private final VacationRepository repo;

    public VacationViewModel(@NonNull Application app) {
        super(app);
        repo = new VacationRepository(app);
    }

    // Vacations
    public LiveData<List<Vacation>> getVacations() { return repo.getAllVacations(); }
    public void save(Vacation vacation) { repo.save(vacation); }
    public void delete(Vacation vacation, Runnable onFail) { repo.delete(vacation, onFail); }
    public Vacation getVacationSync(int id) { return repo.getVacationByIdSync(id); }

    // Excursions
    public LiveData<List<Excursion>> getExcursionsByVacation(int id) { return repo.getExcursionsByVacation(id); }
    public void insertExcursion(Excursion e) { repo.insertExcursion(e); }
    public void updateExcursion(Excursion e) { repo.updateExcursion(e); }
    public void deleteExcursion(Excursion e) { repo.deleteExcursion(e); }
}
