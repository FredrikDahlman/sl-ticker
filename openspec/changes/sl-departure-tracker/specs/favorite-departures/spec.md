## ADDED Requirements

### Requirement: Add favorite departure
The system SHALL allow users to save a departure as a favorite by selecting stop, line, and direction.

#### Scenario: Save new favorite
- **WHEN** user selects a stop, line, and direction
- **AND** clicks "Add to favorites"
- **THEN** system saves the favorite and it appears on the dashboard

#### Scenario: Duplicate favorite
- **WHEN** user tries to add a favorite that already exists (same stop, line, direction)
- **THEN** system displays a message that this favorite already exists

### Requirement: Remove favorite departure
The system SHALL allow users to remove a saved favorite.

#### Scenario: Delete favorite
- **WHEN** user clicks delete on a favorite
- **THEN** system removes the favorite and it no longer appears on dashboard

### Requirement: List user favorites
The system SHALL display all favorites belonging to the logged-in user.

#### Scenario: View favorites list
- **WHEN** user is logged in
- **THEN** system displays only that user's favorites, not other users' favorites

### Requirement: Browse available lines at a stop
The system SHALL allow users to see which lines and directions are available at a selected stop.

#### Scenario: View lines at stop
- **WHEN** user selects a stop from search results
- **THEN** system fetches current departures and displays unique line/direction combinations available
