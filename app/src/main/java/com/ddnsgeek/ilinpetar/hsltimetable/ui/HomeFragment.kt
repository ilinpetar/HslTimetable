package com.ddnsgeek.ilinpetar.hsltimetable.ui

import android.os.Bundle
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.ddnsgeek.ilinpetar.hsltimetable.AppContainer
import com.ddnsgeek.ilinpetar.hsltimetable.R
import com.ddnsgeek.ilinpetar.hsltimetable.data.RefreshLoop
import com.ddnsgeek.ilinpetar.hsltimetable.model.LoadError
import com.ddnsgeek.ilinpetar.hsltimetable.model.UiState
import com.ddnsgeek.ilinpetar.hsltimetable.service.DepartureUpdateService
import com.google.android.material.color.MaterialColors
import java.util.Date

class HomeFragment : Fragment() {

    private val adapter = DepartureAdapter()
    private val container by lazy { AppContainer.from(requireContext()) }
    private val repository get() = container.repository
    private lateinit var refreshLoop: RefreshLoop

    private lateinit var swipe: SwipeRefreshLayout
    private lateinit var progress: ProgressBar
    private lateinit var banner: TextView
    private lateinit var updated: TextView
    private lateinit var stateView: View
    private lateinit var stateIcon: ImageView
    private lateinit var stateTitle: TextView
    private lateinit var stateMessage: TextView
    private lateinit var stateAction: Button

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_home, container, false)
        swipe = view.findViewById(R.id.swipe)
        progress = view.findViewById(R.id.progress)
        banner = view.findViewById(R.id.bannerText)
        updated = view.findViewById(R.id.updatedText)
        stateView = view.findViewById(R.id.stateView)
        stateIcon = view.findViewById(R.id.stateIcon)
        stateTitle = view.findViewById(R.id.stateTitle)
        stateMessage = view.findViewById(R.id.stateMessage)
        stateAction = view.findViewById(R.id.stateAction)
        view.findViewById<RecyclerView>(R.id.list).also {
            it.layoutManager = LinearLayoutManager(requireContext())
            it.adapter = adapter
        }

        refreshLoop = RefreshLoop(repository)
        swipe.setColorSchemeColors(MaterialColors.getColor(view, androidx.appcompat.R.attr.colorPrimary))
        swipe.setProgressBackgroundColorSchemeColor(
            MaterialColors.getColor(view, com.google.android.material.R.attr.colorSurfaceContainerHigh)
        )
        swipe.setOnRefreshListener(repository::refresh)
        repository.state.observe(viewLifecycleOwner, ::render)
        return view
    }

    private fun render(state: UiState) {
        val timetable = state.timetable
        val now = System.currentTimeMillis() / 1000

        // first load shows a spinner; later refreshes show the pull-to-refresh indicator
        progress.isVisible = state.loading && timetable == null
        swipe.isRefreshing = state.loading && timetable != null

        // keep showing the last good data when a refresh fails, with a banner on top
        val error = state.error
        banner.isVisible = timetable != null && error != null
        if (timetable != null && error != null) {
            banner.text = getString(R.string.refresh_failed, ErrorMessages.text(requireContext(), error))
        }

        updated.isVisible = timetable != null
        if (timetable != null) {
            updated.text = getString(
                R.string.updated_at,
                DateFormat.getTimeFormat(requireContext()).format(Date(timetable.updatedAtMillis)),
            )
        }

        var cards = emptyList<StopCard>()
        if (timetable != null) {
            if (timetable.departureCount == 0) {
                showState(R.drawable.ic_state_bus, R.string.state_no_departures_title, getString(R.string.state_no_departures_message))
            } else {
                stateView.isVisible = false
                cards = DepartureRows.build(timetable, now)
            }
            // while the service runs it owns the notification
            if (!state.loading && error == null && !DepartureUpdateService.isRunning) {
                container.notifier.show(timetable.notificationText(now), ongoing = false)
            }
        } else if (error != null) {
            showErrorState(error)
        } else {
            stateView.isVisible = false
        }
        adapter.submitList(cards)
    }

    private fun showErrorState(error: LoadError) {
        val message = ErrorMessages.text(requireContext(), error)
        when (error.kind) {
            LoadError.Kind.NOT_CONFIGURED ->
                showState(R.drawable.ic_state_setup, R.string.state_setup_title, message, R.string.action_open_settings, ::openSettings)
            LoadError.Kind.BAD_KEY ->
                showState(R.drawable.ic_state_error, R.string.state_key_title, message, R.string.action_open_settings, ::openSettings)
            else ->
                showState(R.drawable.ic_state_error, R.string.state_error_title, message, R.string.action_retry, repository::refresh)
        }
    }

    private fun showState(
        @DrawableRes icon: Int,
        @StringRes title: Int,
        message: String,
        @StringRes actionLabel: Int = 0,
        action: (() -> Unit)? = null,
    ) {
        stateIcon.setImageResource(icon)
        stateTitle.setText(title)
        stateMessage.text = message
        stateAction.isVisible = action != null
        if (action != null) {
            stateAction.setText(actionLabel)
            stateAction.setOnClickListener { action() }
        }
        stateView.isVisible = true
    }

    private fun openSettings() {
        (requireActivity() as? TabNavigator)?.showSettings()
    }

    // refresh while visible only; stop polling as soon as the user leaves the screen
    override fun onStart() {
        super.onStart()
        refreshLoop.start()
    }

    override fun onStop() {
        refreshLoop.stop()
        super.onStop()
    }
}
