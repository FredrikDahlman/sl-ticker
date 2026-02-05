## Why

Checking bus departure times requires navigating through the SL app or website, which is inconvenient for daily commuters who just want a quick glance at when the next bus leaves from their regular stops. A dedicated ticker app showing real-time departures from favorite stops provides instant visibility without friction.

## What Changes

- New Quarkus backend service that proxies SL Transport API requests
- New React frontend displaying departure times in a ticker/dashboard format
- Ability to configure and persist favorite departures (stop + line + direction)
- Real-time departure information with auto-refresh

## Capabilities

### New Capabilities

- `user-auth`: User registration and login with username/password
- `stop-search`: Search for stops by name to find their site IDs
- `departure-display`: Show real-time departures for selected stops with line, destination, and expected time
- `favorite-departures`: Save and manage favorite departures (stop + line number + direction) per user

### Modified Capabilities

None - this is a greenfield project.

## Impact

- **New services**: Quarkus backend API, React frontend application
- **External dependencies**: SL Transport API (https://transport.integration.sl.se/v1/)
- **Infrastructure**: Requires hosting for both backend and frontend
- **Data storage**: Favorite departures (stop + line + direction) need persistence
