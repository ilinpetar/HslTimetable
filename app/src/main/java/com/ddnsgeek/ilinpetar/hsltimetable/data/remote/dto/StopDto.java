package com.ddnsgeek.ilinpetar.hsltimetable.data.remote.dto;

import java.util.List;

public record StopDto(String name, String code, List<StopTimeDto> stoptimesWithoutPatterns) {

}
