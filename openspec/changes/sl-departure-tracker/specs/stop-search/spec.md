## ADDED Requirements

### Requirement: Search stops by name
The system SHALL allow users to search for stops by entering a partial name.

#### Scenario: Search with matching results
- **WHEN** user enters a search query that matches one or more stops
- **THEN** system displays a list of matching stops with their names

#### Scenario: Search with no results
- **WHEN** user enters a search query that matches no stops
- **THEN** system displays a message indicating no stops were found

#### Scenario: Empty search query
- **WHEN** user submits an empty search query
- **THEN** system does not perform search and displays no results

### Requirement: Cache site data
The system SHALL cache the list of all sites from the SL API in the database.

#### Scenario: Cache population
- **WHEN** cache is empty or stale (older than 24 hours)
- **AND** a site search is requested
- **THEN** system fetches fresh data from SL API and stores in cache

#### Scenario: Search from cache
- **WHEN** cache is fresh (less than 24 hours old)
- **AND** user performs a search
- **THEN** system queries the local cache without calling SL API
