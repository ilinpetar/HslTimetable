package com.ddnsgeek.ilinpetar.hsltimetable;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Lifecycle;
import com.ddnsgeek.ilinpetar.hsltimetable.ui.AboutFragment;
import com.ddnsgeek.ilinpetar.hsltimetable.ui.HomeFragment;
import com.ddnsgeek.ilinpetar.hsltimetable.ui.TabNavigator;
import com.ddnsgeek.ilinpetar.hsltimetable.ui.SettingsFragment;
import com.ddnsgeek.ilinpetar.hsltimetable.service.DepartureUpdateService;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity implements TabNavigator {

    private static final String TAG_HOME = "home";
    private static final String TAG_SETTINGS = "settings";
    private static final String TAG_ABOUT = "about";
    private static final String STATE_TAB = "tab";

    private int currentTab = R.id.btnHome;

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

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            selectTab(item.getItemId());
            return true;
        });
        bottomNavigationView.setOnItemReselectedListener(item -> {
        });

        var prefs = AppContainer.from(this).prefs();
        // restore the background service (e.g. after a reboot or the system stopping it)
        if (prefs.backgroundUpdates()) {
            DepartureUpdateService.start(this);
        }

        if (savedInstanceState == null) {
            // all tabs live in the activity from the start and are shown/hidden, so switching
            // tabs doesn't recreate them (Home keeps its list and scroll position)
            getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .add(R.id.fragmentPlaceholder, new HomeFragment(), TAG_HOME)
                .add(R.id.fragmentPlaceholder, new SettingsFragment(), TAG_SETTINGS)
                .add(R.id.fragmentPlaceholder, new AboutFragment(), TAG_ABOUT)
                .commitNow();
            // open settings on first run
            currentTab = prefs.hasAnySetting() ? R.id.btnHome : R.id.btnSettings;
        } else {
            currentTab = savedInstanceState.getInt(STATE_TAB, R.id.btnHome);
        }
        selectTab(currentTab);
        bottomNavigationView.setSelectedItemId(currentTab);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_TAB, currentTab);
    }

    @Override
    public void showSettings() {
        ((BottomNavigationView) findViewById(R.id.bottomNavigationView)).setSelectedItemId(R.id.btnSettings);
    }

    private static String tagFor(int menuId) {
        if (menuId == R.id.btnSettings) {
            return TAG_SETTINGS;
        }
        return menuId == R.id.btnAbout ? TAG_ABOUT : TAG_HOME;
    }

    /**
     * Shows one tab and hides the others. Hidden tabs are capped at CREATED so Home stops its
     * refresh loop (it runs from onStart/onStop) while another tab is showing.
     */
    private void selectTab(int menuId) {
        currentTab = menuId;
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(menuId == R.id.btnSettings ? R.string.settings
            : menuId == R.id.btnAbout ? R.string.about : R.string.title_departures);
        var visibleTag = tagFor(menuId);
        var fragmentManager = getSupportFragmentManager();
        var transaction = fragmentManager.beginTransaction().setReorderingAllowed(true);
        for (var tag : new String[]{TAG_HOME, TAG_SETTINGS, TAG_ABOUT}) {
            var fragment = fragmentManager.findFragmentByTag(tag);
            if (fragment == null) {
                continue;
            }
            var visible = tag.equals(visibleTag);
            if (visible) {
                transaction.show(fragment);
            } else {
                transaction.hide(fragment);
            }
            transaction.setMaxLifecycle(fragment, visible ? Lifecycle.State.RESUMED : Lifecycle.State.CREATED);
        }
        transaction.commit();
    }
}
