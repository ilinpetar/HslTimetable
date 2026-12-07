package com.ddnsgeek.ilinpetar.hsltimetable

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import com.ddnsgeek.ilinpetar.hsltimetable.service.DepartureUpdateService
import com.ddnsgeek.ilinpetar.hsltimetable.ui.AboutFragment
import com.ddnsgeek.ilinpetar.hsltimetable.ui.HomeFragment
import com.ddnsgeek.ilinpetar.hsltimetable.ui.SettingsFragment
import com.ddnsgeek.ilinpetar.hsltimetable.ui.TabNavigator
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity(), TabNavigator {

    private var currentTab = R.id.btnHome

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private val bottomNavigation: BottomNavigationView by lazy { findViewById(R.id.bottomNavigationView) }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // targetSdk 35 draws edge-to-edge: keep content clear of the status bar and cutouts
        // (the bottom navigation bar handles the navigation-bar inset itself)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, windowInsets ->
            val bars = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(bars.left, bars.top, bars.right, 0)
            windowInsets
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        bottomNavigation.setOnItemSelectedListener { item ->
            selectTab(item.itemId)
            true
        }
        bottomNavigation.setOnItemReselectedListener { }

        val prefs = AppContainer.from(this).prefs
        // restore the background service (e.g. after a reboot or the system stopping it)
        if (prefs.backgroundUpdates) {
            DepartureUpdateService.start(this)
        }

        if (savedInstanceState == null) {
            // all tabs live in the activity from the start and are shown/hidden, so switching
            // tabs doesn't recreate them (Home keeps its list and scroll position)
            supportFragmentManager.beginTransaction()
                .setReorderingAllowed(true)
                .add(R.id.fragmentPlaceholder, HomeFragment(), TAG_HOME)
                .add(R.id.fragmentPlaceholder, SettingsFragment(), TAG_SETTINGS)
                .add(R.id.fragmentPlaceholder, AboutFragment(), TAG_ABOUT)
                .commitNow()
            // open settings on first run
            currentTab = if (prefs.hasAnySetting) R.id.btnHome else R.id.btnSettings
        } else {
            currentTab = savedInstanceState.getInt(STATE_TAB, R.id.btnHome)
        }
        selectTab(currentTab)
        bottomNavigation.selectedItemId = currentTab
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_TAB, currentTab)
    }

    override fun showSettings() {
        bottomNavigation.selectedItemId = R.id.btnSettings
    }

    private fun tagFor(menuId: Int) = when (menuId) {
        R.id.btnSettings -> TAG_SETTINGS
        R.id.btnAbout -> TAG_ABOUT
        else -> TAG_HOME
    }

    /**
     * Shows one tab and hides the others. Hidden tabs are capped at CREATED so Home stops its
     * refresh loop (it runs from onStart/onStop) while another tab is showing.
     */
    private fun selectTab(menuId: Int) {
        currentTab = menuId
        findViewById<MaterialToolbar>(R.id.toolbar).setTitle(
            when (menuId) {
                R.id.btnSettings -> R.string.settings
                R.id.btnAbout -> R.string.about
                else -> R.string.title_departures
            }
        )
        val visibleTag = tagFor(menuId)
        val transaction = supportFragmentManager.beginTransaction().setReorderingAllowed(true)
        for (tag in listOf(TAG_HOME, TAG_SETTINGS, TAG_ABOUT)) {
            val fragment = supportFragmentManager.findFragmentByTag(tag) ?: continue
            val visible = tag == visibleTag
            if (visible) transaction.show(fragment) else transaction.hide(fragment)
            transaction.setMaxLifecycle(fragment, if (visible) Lifecycle.State.RESUMED else Lifecycle.State.CREATED)
        }
        transaction.commit()
    }

    private companion object {
        const val TAG_HOME = "home"
        const val TAG_SETTINGS = "settings"
        const val TAG_ABOUT = "about"
        const val STATE_TAB = "tab"
    }
}
