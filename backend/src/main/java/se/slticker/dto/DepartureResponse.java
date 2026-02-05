package se.slticker.dto;

public record DepartureResponse(
    String lineDesignation,
    String transportMode,
    String destination,
    String display,
    String scheduled,
    String expected
) {
    public static DepartureResponse from(SLDeparture departure) {
        return new DepartureResponse(
            departure.line().designation(),
            departure.line().transportMode(),
            departure.destination(),
            departure.display(),
            departure.scheduled(),
            departure.expected()
        );
    }
}
