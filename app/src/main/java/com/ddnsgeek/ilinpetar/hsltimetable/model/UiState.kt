package com.ddnsgeek.ilinpetar.hsltimetable.model

/**
 * @property loading   a request is in flight
 * @property timetable last successfully loaded data (kept when a refresh fails), or null if none yet
 * @property error     the latest failed refresh, or null
 */
data class UiState(val loading: Boolean, val timetable: Timetable?, val error: LoadError?)
