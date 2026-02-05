## ADDED Requirements

### Requirement: User registration
The system SHALL allow new users to create an account with a username and password.

#### Scenario: Successful registration
- **WHEN** user submits registration form with valid username and password
- **THEN** system creates the account and logs the user in

#### Scenario: Username already taken
- **WHEN** user submits registration with a username that already exists
- **THEN** system displays an error message indicating the username is taken

#### Scenario: Invalid password
- **WHEN** user submits registration with a password shorter than 3 characters
- **THEN** system displays an error message about password requirements

### Requirement: User login
The system SHALL allow registered users to log in with their username and password.

#### Scenario: Successful login
- **WHEN** user submits correct username and password
- **THEN** system authenticates the user and establishes a session

#### Scenario: Invalid credentials
- **WHEN** user submits incorrect username or password
- **THEN** system displays an error message without revealing which field was wrong

### Requirement: User logout
The system SHALL allow logged-in users to log out.

#### Scenario: Successful logout
- **WHEN** user clicks logout
- **THEN** system ends the session and redirects to login page

### Requirement: Protected routes
The system SHALL require authentication for all non-auth API endpoints.

#### Scenario: Unauthenticated API access
- **WHEN** unauthenticated request is made to a protected endpoint
- **THEN** system returns 401 Unauthorized status
