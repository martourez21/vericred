package com.vericred.creditscore_check.dto;

import lombok.Builder;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
@Builder
public class TestDataSet {
    @JsonProperty("name")
    private String name;

    @JsonProperty("description")
    private String description;

    @JsonProperty("user_data")
    private String userData;

    @JsonProperty("expected_score")
    private Integer expectedScore;

    @JsonProperty("category")
    private String category;
}
