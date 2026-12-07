package com.ddnsgeek.ilinpetar.hsltimetable.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.format.DateFormat;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.ddnsgeek.ilinpetar.hsltimetable.R;
import com.ddnsgeek.ilinpetar.hsltimetable.data.TimetableRepository;
import com.ddnsgeek.ilinpetar.hsltimetable.model.UiState;
import com.ddnsgeek.ilinpetar.hsltimetable.notification.DepartureNotifier;
import com.ddnsgeek.ilinpetar.hsltimetable.service.DepartureUpdateService;
import java.util.Date;
import java.util.List;

public class HomeFragment extends Fragment {

    private static final long REFRESH_INTERVAL_MS = 30_000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final DepartureAdapter adapter = new DepartureAdapter();
    private TimetableRepository repository;
    private DepartureNotifier notifications;

    private SwipeRefreshLayout swipe;
    private ProgressBar progress;
    private TextView banner;
    private TextView updated;
    private TextView empty;

    private final Runnable refreshTask = new Runnable() {
        @Override
        public void run() {
            repository.refresh();
            handler.postDelayed(this, REFRESH_INTERVAL_MS);
        }
    };

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        var view = inflater.inflate(R.layout.fragment_home, container, false);
        swipe = view.findViewById(R.id.swipe);
        progress = view.findViewById(R.id.progress);
        banner = view.findViewById(R.id.bannerText);
        updated = view.findViewById(R.id.updatedText);
        empty = view.findViewById(R.id.emptyText);
        RecyclerView list = view.findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);

        repository = TimetableRepository.get(requireContext());
        notifications = new DepartureNotifier(requireContext());
        swipe.setOnRefreshListener(repository::refresh);
        repository.state().observe(getViewLifecycleOwner(), this::render);
        return view;
    }

    private static String relativeTime(long departureEpochSeconds, long nowSeconds) {
        return DateUtils.getRelativeTimeSpanString(departureEpochSeconds * 1000L, nowSeconds * 1000L,
            DateUtils.MINUTE_IN_MILLIS, DateUtils.FORMAT_ABBREV_RELATIVE).toString();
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

        List<Row> rows = List.of();
        String emptyMessage = null;
        if (hasData) {
            if (timetable.departureCount() == 0) {
                emptyMessage = getString(R.string.no_departures);
            } else {
                rows = DepartureRows.build(timetable, now, HomeFragment::relativeTime);
            }
            // while the service runs it owns the notification
            if (!state.loading() && state.error() == null && !DepartureUpdateService.isRunning()) {
                notifications.show(timetable.notificationText(now), false);
            }
        } else if (state.error() != null) {
            emptyMessage = ErrorMessages.text(requireContext(), state.error());
        }
        adapter.submitList(rows);
        empty.setVisibility(emptyMessage == null ? View.GONE : View.VISIBLE);
        empty.setText(emptyMessage);
    }

    // refresh while visible only; stop polling as soon as the user leaves the screen
    @Override
    public void onStart() {
        super.onStart();
        handler.post(refreshTask);
    }

    @Override
    public void onStop() {
        handler.removeCallbacks(refreshTask);
        super.onStop();
    }
}
