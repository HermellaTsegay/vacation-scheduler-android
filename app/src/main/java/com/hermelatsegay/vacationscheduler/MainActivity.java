package com.hermelatsegay.vacationscheduler;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.hermelatsegay.vacationscheduler.ui.VacationListFragment;

public class MainActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        if (savedInstanceState == null){
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container_view,
                            new com.hermelatsegay.vacationscheduler.ui.HomeFragment())
                    .commit();
        }
    }
}
