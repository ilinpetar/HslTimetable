package com.ddnsgeek.ilinpetar.hsltimetable.ui;

import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.ddnsgeek.ilinpetar.hsltimetable.R;
import com.ddnsgeek.ilinpetar.hsltimetable.AppContainer;
import com.ddnsgeek.ilinpetar.hsltimetable.data.RefreshLoop;
import com.ddnsgeek.ilinpetar.hsltimetable.data.TimetableRepository;
import com.ddnsgeek.ilinpetar.hsltimetable.model.LoadError;
import com.ddnsgeek.ilinpetar.hsltimetable.model.UiState;
import com.ddnsgeek.ilinpetar.hsltimetable.notification.DepartureNotifier;
import com.ddnsgeek.ilinpetar.hsltimetable.service.DepartureUpdateService;
import com.google.android.material.color.MaterialColors;
import java.util.Date;
import java.util.List;

public class HomeFragment extends Fragment {

    private final DepartureAdapter adapter = new DepartureAdapter();
    private TimetableRepository repository;
    private DepartureNotifier notifications;
    private RefreshLoop refreshLoop;

    private SwipeRefreshLayout swipe;
    private ProgressBar progress;
    private TextView banner;
    private TextView updated;
    private View stateView;
    private ImageView stateIcon;
    private TextView stateTitle;
    private TextView stateMessage;
    private Button stateAction;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        var view = inflater.inflate(R.layout.fragment_home, container, false);
        swipe = view.findViewById(R.id.swipe);
        progress = view.findViewById(R.id.progress);
        banner = view.findViewById(R.id.bannerText);
        updated = view.findViewById(R.id.updatedText);
        stateView = view.findViewById(R.id.stateView);
        stateIcon = view.findViewById(R.id.stateIcon);
        stateTitle = view.findViewById(R.id.stateTitle);
        stateMessage = view.findViewById(R.id.stateMessage);
        stateAction = view.findViewById(R.id.stateAction);
        RecyclerView list = view.findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);

        var appContainer = AppContainer.from(requireContext());
        repository = appContainer.repository();
        notifications = appContainer.notifier();
        refreshLoop = new RefreshLoop(repository);
        swipe.setColorSchemeColors(MaterialColors.getColor(view, androidx.appcompat.R.attr.colorPrimary));
        swipe.setProgressBackgroundColorSchemeColor(MaterialColors.getColor(view, com.google.android.material.R.attr.colorSurfaceContainerHigh));
        swipe.setOnRefreshListener(repository::refresh);
        repository.state().observe(getViewLifecycleOwner(), this::render);
        return view;
    }

    private void render(UiState state) {
        var timetable = state.timetable();
        var hasData = timetable != null;
        var now = System.currentTimeMillis() / 1000;

        // first load shows a spinner; later refreshes show the pull-to-refresh indicator
        progress.setVisibility(state.loading() && !hasData ? View.VISIBLE : View.GONE);
        swipe.setRefreshing(state.loading() && hasData);

        // keep showing the last good data when a refresh fails, with a banner on top
        var showBanner = hasData && state.error() != null;
        banner.setVisibility(showBanner ? View.VISIBLE : View.GONE);
        if (showBanner) {
            banner.setText(getString(R.string.refresh_failed, ErrorMessages.text(requireContext(), state.error())));
        }

        if (hasData) {
            updated.setVisibility(View.VISIBLE);
            updated.setText(getString(R.string.updated_at,
                DateFormat.getTimeFormat(requireContext()).format(new Date(timetable.updatedAtMillis()))));
        } else {
            updated.setVisibility(View.GONE);
        }

        List<StopCard> cards = List.of();
        if (hasData) {
            if (timetable.departureCount() == 0) {
                showState(R.drawable.ic_state_bus, R.string.state_no_departures_title,
                    getString(R.string.state_no_departures_message), 0, null);
            } else {
                hideState();
                cards = DepartureRows.build(timetable, now);
            }
            // while the service runs it owns the notification
            if (!state.loading() && state.error() == null && !DepartureUpdateService.isRunning()) {
                notifications.show(timetable.notificationText(now), false);
            }
        } else if (state.error() != null) {
            showErrorState(state.error());
        } else {
            hideState();
        }
        adapter.submitList(cards);
    }

    private void showErrorState(LoadError error) {
        var message = ErrorMessages.text(requireContext(), error);
        switch (error.kind()) {
            case NOT_CONFIGURED -> showState(R.drawable.ic_state_setup, R.string.state_setup_title, message,
                R.string.action_open_settings, this::openSettings);
            case BAD_KEY -> showState(R.drawable.ic_state_error, R.string.state_key_title, message,
                R.string.action_open_settings, this::openSettings);
            default -> showState(R.drawable.ic_state_error, R.string.state_error_title, message,
                R.string.action_retry, repository::refresh);
        }
    }

    private void showState(@DrawableRes int icon, @StringRes int title, String message,
                           @StringRes int actionLabel, Runnable action) {
        stateIcon.setImageResource(icon);
        stateTitle.setText(title);
        stateMessage.setText(message);
        stateAction.setVisibility(action == null ? View.GONE : View.VISIBLE);
        if (action != null) {
            stateAction.setText(actionLabel);
            stateAction.setOnClickListener(v -> action.run());
        }
        stateView.setVisibility(View.VISIBLE);
    }

    private void hideState() {
        stateView.setVisibility(View.GONE);
    }

    private void openSettings() {
        if (requireActivity() instanceof TabNavigator navigator) {
            navigator.showSettings();
        }
    }

    // refresh while visible only; stop polling as soon as the user leaves the screen
    @Override
    public void onStart() {
        super.onStart();
        refreshLoop.start();
    }

    @Override
    public void onStop() {
        refreshLoop.stop();
        super.onStop();
    }
}
