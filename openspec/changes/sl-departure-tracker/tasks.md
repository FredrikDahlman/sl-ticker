## 1. Project Setup

- [x] 1.1 Create Quarkus Maven project (Java 25) with extensions: resteasy-reactive-jackson, hibernate-orm-panache, jdbc-h2, security, elytron-security-jdbc
- [x] 1.2 Create React project with Vite and TypeScript
- [x] 1.3 Configure CORS in Quarkus for local development
- [x] 1.4 Set up H2 database configuration in application.properties

## 2. Backend: Database Entities

- [x] 2.1 Create User entity with id, username, passwordHash fields
- [x] 2.2 Create Favorite entity with id, userId, siteId, siteName, lineDesignation, direction fields
- [x] 2.3 Create SiteCache entity with id, siteId, name, lastUpdated fields
- [x] 2.4 Create Flyway migrations for all tables

## 3. Backend: Authentication

- [x] 3.1 Write tests for UserService (register, authenticate)
- [x] 3.2 Implement UserService with bcrypt password hashing
- [x] 3.3 Write tests for AuthResource endpoints
- [x] 3.4 Implement POST /api/auth/register endpoint
- [x] 3.5 Implement POST /api/auth/login endpoint with session creation
- [x] 3.6 Implement POST /api/auth/logout endpoint
- [x] 3.7 Configure security to protect /api/* except /api/auth/*

## 4. Backend: Site Cache & Search

- [x] 4.1 Write tests for SLTransportClient (mock external API)
- [x] 4.2 Implement SLTransportClient to fetch sites from SL API
- [x] 4.3 Write tests for SiteCacheService (cache freshness, search)
- [x] 4.4 Implement SiteCacheService with 24-hour cache refresh logic
- [x] 4.5 Write tests for SiteResource endpoints
- [x] 4.6 Implement GET /api/sites?query={name} endpoint

## 5. Backend: Departures API

- [x] 5.1 Write tests for DepartureService (fetch, filter by line/direction)
- [x] 5.2 Implement SLTransportClient method to fetch departures for a site
- [x] 5.3 Implement DepartureService to return up to 3 departures per line/direction
- [x] 5.4 Write tests for DepartureResource endpoint
- [x] 5.5 Implement GET /api/sites/{siteId}/departures endpoint

## 6. Backend: Favorites API

- [x] 6.1 Write tests for FavoriteService (CRUD operations, user isolation)
- [x] 6.2 Implement FavoriteService with duplicate detection
- [x] 6.3 Write tests for FavoriteResource endpoints
- [x] 6.4 Implement GET /api/favorites endpoint (current user only)
- [x] 6.5 Implement POST /api/favorites endpoint
- [x] 6.6 Implement DELETE /api/favorites/{id} endpoint

## 7. Frontend: Setup & Auth

- [x] 7.1 Set up Vitest and React Testing Library
- [x] 7.2 Create API client with fetch wrapper for auth endpoints
- [x] 7.3 Write tests for AuthContext (login state management)
- [x] 7.4 Implement AuthContext provider with session handling
- [x] 7.5 Write tests for LoginForm component
- [x] 7.6 Implement LoginForm component
- [x] 7.7 Write tests for RegisterForm component
- [x] 7.8 Implement RegisterForm component
- [x] 7.9 Implement protected route wrapper

## 8. Frontend: Dashboard & Departures

- [x] 8.1 Write tests for DepartureCard component (displays up to 3 times)
- [x] 8.2 Implement DepartureCard component
- [x] 8.3 Write tests for Dashboard component (empty state, with favorites)
- [x] 8.4 Implement Dashboard component with favorites list
- [x] 8.5 Write tests for useAutoRefresh hook (30-second interval)
- [x] 8.6 Implement useAutoRefresh hook
- [x] 8.7 Add manual refresh button to Dashboard
- [x] 8.8 Implement error state display for API failures

## 9. Frontend: Favorites Management

- [x] 9.1 Write tests for StopSearch component
- [x] 9.2 Implement StopSearch component with debounced input
- [x] 9.3 Write tests for LineSelector component (shows available lines at stop)
- [x] 9.4 Implement LineSelector component
- [x] 9.5 Write tests for AddFavoriteFlow component
- [x] 9.6 Implement AddFavoriteFlow (search → select stop → select line → save)
- [x] 9.7 Add delete button to DepartureCard
- [x] 9.8 Implement delete favorite functionality

## 10. Integration & Polish

- [x] 10.1 Write end-to-end test for full user flow (register → add favorite → view departures)
- [x] 10.2 Add loading states to all async operations
- [x] 10.3 Style components for mobile-friendly display
- [x] 10.4 Add logout button to header
- [ ] 10.5 Test on mobile browser
