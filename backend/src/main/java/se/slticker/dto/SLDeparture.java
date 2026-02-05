package se.slticker.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SLDeparture(
    @JsonProperty("line") SLLine line,
    @JsonProperty("destination") String destination,
    @JsonProperty("display") String display,
    @JsonProperty("scheduled") String scheduled,
    @JsonProperty("expected") String expected
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SLLine(
        @JsonProperty("designation") String designation,
        @JsonProperty("transport_mode") String transportMode
    ) {}
}
