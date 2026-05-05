package com.diplom.diplom.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDate;

@Data
public class ReportRequest {

    @JsonProperty("reportType")
    private String reportType;

    @JsonProperty("startDate")
    private LocalDate startDate;

    @JsonProperty("endDate")
    private LocalDate endDate;

    @JsonProperty("includeSuggestions")
    private Boolean includeSuggestions = true;

    @JsonProperty("includeStatistics")
    private Boolean includeStatistics = true;

    @JsonProperty("reportFormat")
    private String reportFormat = "DETAILED";
}