package com.hermelatsegay.vacationscheduler.data;

import android.app.Application;
import androidx.lifecycle.LiveData;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class VacationRepository {
    private final VacationDao vacationDao;
    private final ExcursionDao excursionDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public VacationRepository(Application app) {
        AppDatabase db = AppDatabase.getDatabase(app);
        vacationDao = db.vacationDao();
        excursionDao = db.excursionDao();
    }

    // ---------- Vacations ----------
    public LiveData<List<Vacation>> getAllVacations() {
        return vacationDao.getAllVacationsLive();
    }

    public Vacation getVacationByIdSync(int id) {
        return vacationDao.getVacationById(id);
    }

    public void save(Vacation v) {
        executor.execute(() -> {
            if (v.vacationId == 0) vacationDao.insert(v);
            else vacationDao.update(v);
        });
    }

    public void delete(Vacation v, Runnable onFail) {
        executor.execute(() -> {
            int count = excursionDao.getExcursionCountForVacation(v.vacationId);
            if (count == 0) vacationDao.delete(v);
            else if (onFail != null) onFail.run();
        });
    }

    // ---------- Excursions ----------
    public LiveData<List<Excursion>> getExcursionsByVacation(int vacationId) {
        return excursionDao.getExcursionsLiveForVacation(vacationId);
    }

    public void insertExcursion(Excursion e) {
        executor.execute(() -> excursionDao.insert(e));
    }

    public void updateExcursion(Excursion e) {
        executor.execute(() -> excursionDao.update(e));
    }

    public void deleteExcursion(Excursion e) {
        executor.execute(() -> excursionDao.delete(e));
    }
}
