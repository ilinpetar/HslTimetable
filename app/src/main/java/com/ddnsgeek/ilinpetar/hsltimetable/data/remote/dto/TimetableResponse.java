package com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto;

import java.util.List;

/** Response of the Digitransit stops query. Field names must match the JSON (Gson reflection). */
public record TimetableResponse(Data data) {

    public record Data(List<StopDto> stops) {

    }
}
