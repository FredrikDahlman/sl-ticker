## ADDED Requirements

### Requirement: User can create a group
The system SHALL allow authenticated users to create named groups for organizing favorites.

#### Scenario: Create group successfully
- **WHEN** user submits POST /api/groups with name "Home"
- **THEN** system creates a group owned by the user and returns the group with its ID

#### Scenario: Create group with empty name
- **WHEN** user submits POST /api/groups with empty name
- **THEN** system returns 400 Bad Request

#### Scenario: Create group without authentication
- **WHEN** unauthenticated user submits POST /api/groups
- **THEN** system returns 401 Unauthorized

### Requirement: User can list their groups
The system SHALL return all groups owned by the authenticated user.

#### Scenario: List groups
- **WHEN** user submits GET /api/groups
- **THEN** system returns array of groups owned by the user

#### Scenario: List groups shows only user's groups
- **WHEN** user A has groups and user B requests GET /api/groups
- **THEN** system returns only user B's groups, not user A's

### Requirement: User can rename a group
The system SHALL allow users to rename groups they own.

#### Scenario: Rename group successfully
- **WHEN** user submits PUT /api/groups/{id} with new name
- **THEN** system updates the group name and returns the updated group

#### Scenario: Rename group not owned by user
- **WHEN** user submits PUT /api/groups/{id} for a group they don't own
- **THEN** system returns 404 Not Found

### Requirement: User can delete a group
The system SHALL allow users to delete groups they own. Favorites in the deleted group MUST be moved to the default group.

#### Scenario: Delete group moves favorites to default
- **WHEN** user deletes a group containing favorites
- **THEN** system deletes the group and sets group_id to null on all affected favorites

#### Scenario: Delete empty group
- **WHEN** user deletes a group with no favorites
- **THEN** system deletes the group

#### Scenario: Delete group not owned by user
- **WHEN** user submits DELETE /api/groups/{id} for a group they don't own
- **THEN** system returns 404 Not Found

### Requirement: Favorite can be assigned to a group
The system SHALL allow favorites to be assigned to a group when created. Favorites without a group SHALL belong to the default group.

#### Scenario: Create favorite with group
- **WHEN** user creates a favorite with groupId parameter
- **THEN** system creates the favorite linked to that group

#### Scenario: Create favorite without group
- **WHEN** user creates a favorite without groupId parameter
- **THEN** system creates the favorite with null group_id (default group)

#### Scenario: Create favorite with invalid group
- **WHEN** user creates a favorite with groupId for a group they don't own
- **THEN** system returns 400 Bad Request

### Requirement: Favorites can be filtered by group
The system SHALL allow fetching favorites filtered by group.

#### Scenario: Fetch favorites for specific group
- **WHEN** user submits GET /api/favorites?groupId={id}
- **THEN** system returns only favorites belonging to that group

#### Scenario: Fetch favorites for default group
- **WHEN** user submits GET /api/favorites?groupId=default
- **THEN** system returns only favorites with null group_id

#### Scenario: Fetch all favorites
- **WHEN** user submits GET /api/favorites without groupId parameter
- **THEN** system returns all favorites for the user

### Requirement: UI displays group selector
The system SHALL display a group selector allowing users to switch between groups.

#### Scenario: Show group selector with groups
- **WHEN** user has created groups
- **THEN** UI displays "My Favorites" plus all user groups as selectable options

#### Scenario: Show only default when no groups exist
- **WHEN** user has no groups
- **THEN** UI displays only "My Favorites" option

#### Scenario: Selected group persists across sessions
- **WHEN** user selects a group and reloads the page
- **THEN** UI restores the previously selected group from localStorage

### Requirement: UI allows group management
The system SHALL provide UI for creating, renaming, and deleting groups.

#### Scenario: Create group from UI
- **WHEN** user clicks add group and enters a name
- **THEN** system creates the group and adds it to the selector

#### Scenario: Rename group from UI
- **WHEN** user edits a group name
- **THEN** system updates the group name

#### Scenario: Delete group from UI
- **WHEN** user deletes a group
- **THEN** system deletes the group and moves its favorites to default
