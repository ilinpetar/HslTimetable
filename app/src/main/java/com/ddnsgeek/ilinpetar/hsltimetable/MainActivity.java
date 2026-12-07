package com.ddnsgeek.ilinpetar.hsltimetable;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.preference.PreferenceManager;
import com.ddnsgeek.ilinpetar.hsltimetable.fragment.AboutFragment;
import com.ddnsgeek.ilinpetar.hsltimetable.fragment.HomeFragment;
import com.ddnsgeek.ilinpetar.hsltimetable.fragment.SettingsFragment;
import com.ddnsgeek.ilinpetar.hsltimetable.notification.NotificationHelper;
import com.ddnsgeek.ilinpetar.hsltimetable.service.TimetableService;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private final androidx.activity.result.ActivityResultLauncher<String> notificationPermission =
        registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // targetSdk 35 draws edge-to-edge: keep content clear of the status bar and cutouts
        // (the bottom navigation bar handles the navigation-bar inset itself)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()
                | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            return windowInsets;
        });

        new NotificationHelper(this).createChannel();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (R.id.btnHome == item.getItemId()) {
                setCurrentFragment(new HomeFragment());
            } else if (R.id.btnSettings == item.getItemId()) {
                setCurrentFragment(new SettingsFragment());
            } else if (R.id.btnAbout == item.getItemId()) {
                setCurrentFragment(new AboutFragment());
            }
            return true;
        });
        bottomNavigationView.setOnItemReselectedListener(item -> {
        });

        // restore the background service (e.g. after a reboot or the system stopping it)
        if (PreferenceManager.getDefaultSharedPreferences(this).getBoolean(TimetableService.PREF_KEY, false)) {
            TimetableService.start(this);
        }

        // on a fresh start show home (or settings on first run); after recreation the
        // FragmentManager restores the previous fragment itself
        if (savedInstanceState == null) {
            var firstRun = PreferenceManager.getDefaultSharedPreferences(this).getAll().isEmpty();
            setCurrentFragment(firstRun ? new SettingsFragment() : new HomeFragment());
        }
    }

    private void setCurrentFragment(Fragment fragment) {
        getSupportFragmentManager()
            .beginTransaction()
            .replace(R.id.fragmentPlaceholder, fragment)
            .commit();
    }
}
