package com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto;

public record StopTimeDto(Long serviceDay, Long realtimeArrival, String headsign, TripDto trip) {

}
