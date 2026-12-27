package net.engineeringdigest.journalApp.api.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class QuotesResponse {
    @JsonProperty("activity")
    private String activity;

    private String title;
    private String body;
    private long userId;
}
