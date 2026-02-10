## ADDED Requirements

### Requirement: Transport mode emoji display
The system SHALL display an emoji indicator for each transport mode to provide visual distinction between transport types.

#### Scenario: Bus departure shows bus emoji
- **WHEN** a departure has transportMode "BUS"
- **THEN** the system displays 🚌 before the line designation

#### Scenario: Metro departure shows metro emoji
- **WHEN** a departure has transportMode "METRO"
- **THEN** the system displays 🚇 before the line designation

#### Scenario: Tram departure shows tram emoji
- **WHEN** a departure has transportMode "TRAM"
- **THEN** the system displays 🚋 before the line designation

#### Scenario: Train departure shows train emoji
- **WHEN** a departure has transportMode "TRAIN"
- **THEN** the system displays 🚂 before the line designation

#### Scenario: Ferry departure shows ferry emoji
- **WHEN** a departure has transportMode "FERRY" or "SHIP"
- **THEN** the system displays ⛴️ before the line designation

#### Scenario: Unknown transport mode shows generic icon
- **WHEN** a departure has an unrecognized transportMode
- **THEN** the system displays 🚏 before the line designation

### Requirement: Emoji in line selector
The system SHALL display transport mode emojis in the line selection list when adding favorites.

#### Scenario: Line selector shows emoji for each option
- **WHEN** user views line selection after choosing a stop
- **THEN** each line option displays the appropriate transport emoji before the line number

### Requirement: Desktop responsive layout
The system SHALL display departure cards in a 3-column grid on desktop screens.

#### Scenario: Three columns on large screens
- **WHEN** viewport width is 900px or greater
- **THEN** the favorites grid displays 3 columns

#### Scenario: Two columns on medium screens
- **WHEN** viewport width is between 600px and 899px
- **THEN** the favorites grid displays 2 columns

#### Scenario: Single column on small screens
- **WHEN** viewport width is less than 600px
- **THEN** the favorites grid displays 1 column
