package com.ddnsgeek.ilinpetar.hsltimetable.model;

/**
 * @param loading   a request is in flight
 * @param timetable last successfully loaded data (kept when a refresh fails), or null if none yet
 * @param error     message about the latest failed refresh, or null
 */
public record UiState(boolean loading, Timetable timetable, String error) {

}
