## ADDED Requirements

### Requirement: Display departures for favorites
The system SHALL display real-time departure information for all of the user's favorite departures.

#### Scenario: Display departure times
- **WHEN** user views the main dashboard
- **THEN** system displays each favorite with stop name, line number, direction, and up to 3 next departure times

#### Scenario: No favorites configured
- **WHEN** user has no favorites saved
- **THEN** system displays a message prompting user to add favorites

#### Scenario: Fewer than 3 departures available
- **WHEN** a favorite has fewer than 3 upcoming departures
- **THEN** system displays only the available departures

### Requirement: Auto-refresh departures
The system SHALL automatically refresh departure times at regular intervals.

#### Scenario: Periodic refresh
- **WHEN** 30 seconds have passed since last refresh
- **THEN** system fetches updated departure times for all displayed favorites

#### Scenario: Manual refresh
- **WHEN** user clicks refresh button
- **THEN** system immediately fetches updated departure times

### Requirement: Filter departures by line and direction
The system SHALL show only departures matching the saved line and direction for each favorite.

#### Scenario: Multiple lines at same stop
- **WHEN** a stop has departures for multiple lines
- **AND** user has saved only one specific line/direction
- **THEN** system displays only departures for the saved line/direction

### Requirement: Handle API errors gracefully
The system SHALL display appropriate messages when departure data cannot be fetched.

#### Scenario: SL API unavailable
- **WHEN** the SL Transport API is unreachable
- **THEN** system displays an error message and retries on next refresh cycle
