## Context

Greenfield application to display real-time SL bus/train departures. The SL Transport API is publicly available at `https://transport.integration.sl.se/v1/` with no authentication required.

Key API endpoints:
- `GET /sites?expand=true` - List all sites (stops)
- `GET /sites/{siteId}/departures` - Get departures for a site

A favorite departure is a combination of: site ID + line designation + direction.

## Goals / Non-Goals

**Goals:**
- Quick-glance departure times for configured favorites
- Simple setup flow: search stop → pick line+direction → save
- Auto-refreshing display
- Works on desktop and mobile browsers
- Multi-device access via user accounts

**Non-Goals:**
- Journey planning or route suggestions
- Notifications or alerts
- Offline support

## Decisions

### Authentication: Form-based with multiple users
**Choice:** Username/password authentication with Quarkus Security

**Rationale:** Simple to implement, no external dependencies (Google, etc.), each user gets their own favorites.

**Implementation:**
- `quarkus-security` extension with form-based login
- Passwords hashed with bcrypt in database
- Session cookie for authenticated state
- Registration endpoint for new users

### Backend: Quarkus with REST proxy
**Choice:** Quarkus Java backend proxying SL API calls

**Build:** Maven with Java 25

**Rationale:** Avoids CORS issues from browser, allows future caching/rate-limiting, provides a stable API even if SL changes theirs.

**Alternatives considered:**
- Direct browser calls to SL API → CORS blocked
- Node.js backend → Quarkus preferred per requirements

### Frontend: React SPA
**Choice:** React single-page application with Vite

**Rationale:** Fast development, good component model for the ticker display, wide ecosystem.

### Data persistence: H2 database
**Choice:** Lightweight H2 database on the backend

**Rationale:** Enables access from multiple devices (computer and phone) without user accounts. Single shared favorites list.

**Alternatives considered:**
- localStorage → Device-specific, no cross-device access
- PostgreSQL/MySQL → Overkill for this use case

**Tables:**
- `users` - User accounts (username, password_hash)
- `favorites` - Saved departures per user (user_id, site_id, site_name, line_designation, direction)
- `sites_cache` - Cached site data from SL API

### Site caching
**Choice:** Cache sites data in database, refresh daily

**Rationale:** The `/sites` endpoint returns a large dataset that rarely changes. Caching avoids repeated large fetches and improves search performance.

**Strategy:**
- On first request or if cache is stale (>24h), fetch from SL API and store
- Search queries hit the local cache
- Background refresh optional

### API structure
**Backend endpoints:**

Auth (public):
- `POST /api/auth/register` - Create new user account
- `POST /api/auth/login` - Login, returns session cookie
- `POST /api/auth/logout` - Logout, clears session

Protected (require auth):
- `GET /api/sites?query={name}` - Search sites by name (from cache)
- `GET /api/sites/{siteId}/departures` - Get departures for a site
- `GET /api/favorites` - List current user's favorites
- `POST /api/favorites` - Add a favorite for current user
- `DELETE /api/favorites/{id}` - Remove a favorite

Frontend filters departures client-side to match saved line+direction.

### Refresh strategy
**Choice:** Poll every 30 seconds

**Rationale:** Balance between freshness and API courtesy. SL documentation asks to avoid excessive requests.

### Development approach: Clean Code + TDD
**Choice:** Follow Clean Code principles with Test-Driven Development

**Backend (Quarkus):**
- Small, focused classes with single responsibility
- Dependency injection for testability
- Repository pattern for data access
- Service layer for business logic
- Write tests first (JUnit 5 + Mockito)
- Integration tests with `@QuarkusTest`

**Frontend (React):**
- Small, reusable components
- Custom hooks for shared logic
- Tests with Vitest + React Testing Library
- Component tests before implementation

## Risks / Trade-offs

**SL API changes or downtime** → Display error state, retry with backoff. Site cache still works.

**No rate limiting on SL API** → Keep refresh interval reasonable (30s), site caching reduces load significantly.

**Stale site cache** → Sites rarely change, 24h refresh is sufficient. Manual refresh endpoint if needed.

**Password security** → Bcrypt hashing, HTTPS required in production. No password reset flow initially (can add later).
