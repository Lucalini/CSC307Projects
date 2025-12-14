# PlanIT Poker (Mimic) - User Stories (INVEST) + Estimation Points

## Final Project - CSC 307
**Author:** Luca Verweyen (@Lucalini)  
**Last Updated:** December 2025

## Overview

This document outlines the user stories that guided the development of the distributed PlanIT Poker system. Each story represents a specific functionality or feature from the perspective of different types of users.

## Estimation Scale

- Story points use a Fibonacci-ish scale: **1, 2, 3, 5, 8, 13**
- Estimate includes: UI work + networking/messages + basic validation/testing

## Story Point Estimates (by Story ID)

| Story ID | Short Name | Points |
|---|---|---:|
| 1.1 | Player Login | 3 |
| 1.2 | Connection Management (reconnect) | 8 |
| 2.1 | Create Planning Room | 5 |
| 2.2 | Join Existing Room | 3 |
| 2.3 | Room Discovery (Lobby list) | 5 |
| 2.4 | Leave Room | 2 |
| 3.1 | Start Voting Session | 3 |
| 3.2 | Submit Estimate | 3 |
| 3.3 | View Voting Progress | 3 |
| 3.4 | Reveal Estimates | 5 |
| 3.5 | End Voting Round | 2 |
| 4.1 | Distributed Messaging (MQTT topics + JSON) | 8 |
| 4.2 | Event Notifications (UI updates) | 5 |
| 4.3 | Player Activity Tracking | 5 |
| 5.1 | Intuitive Navigation (Login→Lobby→Game) | 3 |
| 5.2 | Real-time Game State Display | 5 |
| 5.3 | Responsive/Usable UI Layout | 3 |
| 5.4 | Error Handling + Feedback | 3 |
| 6.1 | Room Lifecycle Management (cleanup/timeouts) | 8 |
| 6.2 | Message Factory Pattern | 2 |
| 6.3 | Observer Pattern (engine→UI) | 3 |
| 6.4 | Singleton Pattern (broker/manager) | 2 |
| T.1 | MQTT Broker Integration (technical) | 8 |
| T.2 | JSON Message Serialization (technical) | 3 |
| T.3 | Design Pattern Implementation (technical) | 3 |

## INVEST Notes (how these stories comply)

- **Independent**: Some stories depend on MQTT + basic rooms (noted in the “Dependencies” section).
- **Negotiable**: Acceptance criteria can be trimmed/expanded without breaking the story framing.
- **Valuable**: Each story delivers user-visible value (or, for T.* stories, developer/system value).
- **Estimable**: Each has clear scope and constraints.
- **Small**: Large items (MQTT + lifecycle) are sized higher (8) but still within a sprint-scale unit.
- **Testable**: Acceptance criteria are written as observable behaviors.

---

## Epic 1: User Authentication and Connection

### Story 1.1: Player Login
**As a** team member  
**I want to** enter my name and connect to the PlanIT Poker system  
**So that** I can participate in planning sessions with my team

**Acceptance Criteria:**
- Player can enter a display name (2-30 characters)
- System generates unique player ID for session management
- Connection to MQTT broker is established
- Player receives confirmation of successful connection
- Invalid names are rejected with clear error messages

### Story 1.2: Connection Management
**As a** system user  
**I want to** have reliable connection handling  
**So that** I don't lose my session due to network issues

**Acceptance Criteria:**
- System automatically reconnects to MQTT broker if connection is lost
- Player state is maintained during brief disconnections
- Reconnection notifications are displayed to the user
- Graceful degradation when network is unavailable

---

## Epic 2: Room Management

### Story 2.1: Create Planning Room
**As a** Scrum Master or team lead  
**I want to** create a new planning poker room  
**So that** my team can estimate user stories together

**Acceptance Criteria:**
- Room creator becomes the moderator
- Room has a unique ID and display name
- Room is visible in the lobby for other players to join
- Room settings can be configured (estimate values, auto-reveal)
- System prevents duplicate room names

### Story 2.2: Join Existing Room
**As a** team member  
**I want to** join an existing planning room  
**So that** I can participate in the estimation session

**Acceptance Criteria:**
- Player can see list of available rooms in lobby
- Room information shows: name, current players, status, moderator
- Player can join room with a single click
- Room capacity limits are enforced
- Player receives confirmation when successfully joined

### Story 2.3: Room Discovery
**As a** team member  
**I want to** see all active planning rooms  
**So that** I can find and join the correct session

**Acceptance Criteria:**
- Lobby displays real-time list of active rooms
- Room list refreshes automatically and manually
- Room information includes current status and player count
- Closed or full rooms are clearly indicated
- Search/filter functionality for large numbers of rooms

### Story 2.4: Leave Room
**As a** participant  
**I want to** leave a planning room  
**So that** I can exit the session when needed

**Acceptance Criteria:**
- Player can leave room with confirmation dialog
- Other participants are notified when someone leaves
- Player returns to lobby after leaving
- Player's estimates are preserved if they rejoin quickly
- Room is closed automatically if all players leave

---

## Epic 3: Planning Poker Gameplay

### Story 3.1: Start Voting Session
**As a** moderator  
**I want to** start voting on a user story  
**So that** the team can provide their estimates

**Acceptance Criteria:**
- Moderator can enter story description
- Voting session starts for all participants
- All previous estimates are cleared
- Participants see the story being estimated
- System prevents starting new vote while one is active

### Story 3.2: Submit Estimate
**As a** team member  
**I want to** submit my estimate for a story  
**So that** I can contribute to the planning process

**Acceptance Criteria:**
- Player can select from predefined estimate values (Fibonacci sequence)
- Selected estimate is highlighted in the UI
- Other players see that I have voted (without seeing my estimate)
- Player can change estimate before cards are revealed
- Invalid estimates are rejected

### Story 3.3: View Voting Progress
**As a** participant  
**I want to** see who has voted  
**So that** I know when we're ready to reveal estimates

**Acceptance Criteria:**
- Player list shows voting status for each participant
- Real-time updates when someone submits an estimate
- Visual indicators for voted/not voted status
- Total count of votes submitted vs expected
- Moderator sees when all players have voted

### Story 3.4: Reveal Estimates
**As a** moderator  
**I want to** reveal all estimates simultaneously  
**So that** the team can see the range of estimates and discuss

**Acceptance Criteria:**
- Moderator can reveal cards when ready
- All estimates are displayed with player names
- Results are preserved for reference during discussion
- Option for automatic reveal when all players vote
- Statistics summary (average, median, range) is calculated

### Story 3.5: End Voting Round
**As a** moderator  
**I want to** end the current voting round  
**So that** we can move to the next story or conclude the session

**Acceptance Criteria:**
- Moderator can end voting at any time
- Current estimates are preserved for review
- System is ready for next story estimation
- Previous results remain visible
- Clear indication that voting round has ended

---

## Epic 4: Real-time Communication

### Story 4.1: Distributed Messaging
**As a** system  
**I want to** use MQTT for real-time communication  
**So that** all participants receive immediate updates

**Acceptance Criteria:**
- All game events are broadcast via MQTT
- Messages are delivered with QoS level 1 (at least once)
- Room-specific and global message channels
- Message serialization uses JSON format
- Failed message delivery is handled gracefully

### Story 4.2: Event Notifications
**As a** participant  
**I want to** receive real-time notifications of game events  
**So that** I stay informed of session progress

**Acceptance Criteria:**
- Instant notification when voting starts/ends
- Real-time updates when players join/leave
- Immediate visibility of estimate submissions
- Game state changes are reflected in UI
- Network issues don't break the user experience

### Story 4.3: Player Activity Tracking
**As a** moderator  
**I want to** see player activity and connection status  
**So that** I can manage the session effectively

**Acceptance Criteria:**
- Player list shows online/offline status
- Last activity timestamps are tracked
- Inactive players are clearly marked
- Automatic cleanup of disconnected players
- Moderator can see who is actively participating

---

## Epic 5: User Interface and Experience

### Story 5.1: Intuitive Navigation
**As a** user  
**I want to** easily navigate between different screens  
**So that** I can use the application efficiently

**Acceptance Criteria:**
- Clear navigation flow: Login → Lobby → Game
- Consistent UI design across all screens
- Breadcrumb or status indicators showing current location
- Easy way to return to previous screens
- Keyboard shortcuts for common actions

### Story 5.2: Real-time Game State Display
**As a** participant  
**I want to** see the current game state clearly  
**So that** I know what action to take next

**Acceptance Criteria:**
- Current story being estimated is prominently displayed
- Game phase (waiting, voting, revealed) is clearly indicated
- Player list with voting status is visible
- Estimate buttons are enabled/disabled appropriately
- Clear visual feedback for user actions

### Story 5.3: Responsive Design
**As a** user on different devices  
**I want to** have a consistent experience  
**So that** I can participate regardless of my device

**Acceptance Criteria:**
- UI adapts to different screen sizes
- All functionality is accessible on smaller screens
- Touch-friendly interface elements
- Readable fonts and appropriate spacing
- Performance is acceptable on older hardware

### Story 5.4: Error Handling and Feedback
**As a** user  
**I want to** receive clear feedback about errors  
**So that** I can understand and resolve issues

**Acceptance Criteria:**
- Clear error messages for common issues
- Visual indicators for successful actions
- Loading states for network operations
- Graceful handling of network failures
- Help text for complex features

---

## Epic 6: System Administration

### Story 6.1: Room Lifecycle Management
**As a** system administrator  
**I want to** manage room lifecycles automatically  
**So that** system resources are used efficiently

**Acceptance Criteria:**
- Inactive rooms are automatically closed after timeout
- Player connections are monitored and cleaned up
- Room capacity limits are enforced
- System performance monitoring and logging
- Graceful handling of moderator disconnection

### Story 6.2: Message Factory Pattern
**As a** developer  
**I want to** use the Factory pattern for message creation  
**So that** message construction is consistent and reliable

**Acceptance Criteria:**
- Factory methods for all message types
- Consistent message structure and validation
- Type-safe message creation
- Easy to extend with new message types
- Comprehensive message validation

### Story 6.3: Observer Pattern Implementation
**As a** developer  
**I want to** use the Observer pattern for game state management  
**So that** UI updates are automatic and consistent

**Acceptance Criteria:**
- Game engine notifies observers of state changes
- UI components register as observers
- Automatic UI updates when game state changes
- Decoupled architecture between game logic and UI
- Easy to add new types of observers

### Story 6.4: Singleton Pattern for Services
**As a** developer  
**I want to** use Singleton pattern for service management  
**So that** there is centralized control of shared resources

**Acceptance Criteria:**
- Single MQTT broker instance across application
- Centralized room management service
- Thread-safe singleton implementations
- Proper initialization and cleanup
- Configuration management through singletons

---

## Technical User Stories

### Story T.1: MQTT Broker Integration
**As a** system  
**I want to** integrate with MQTT broker  
**So that** distributed communication is reliable

**Acceptance Criteria:**
- Connection to Eclipse Paho MQTT broker
- Automatic reconnection on connection loss
- Proper subscription management
- Message persistence during disconnections
- QoS level configuration

### Story T.2: JSON Message Serialization
**As a** system  
**I want to** serialize messages to JSON  
**So that** message format is standardized and extensible

**Acceptance Criteria:**
- All messages use consistent JSON schema
- Message validation before sending
- Proper error handling for malformed messages
- Version compatibility for message formats
- Efficient serialization/deserialization

### Story T.3: Design Pattern Implementation
**As a** developer  
**I want to** implement required design patterns  
**So that** the code follows best practices and is maintainable

**Acceptance Criteria:**
- Observer pattern for game state management
- Factory pattern for message creation
- Singleton pattern for service management
- Proper separation of concerns
- Clean architecture with defined interfaces

---

## Definition of Done

For each user story to be considered complete:

1. **Functionality:** All acceptance criteria are met
2. **Code Quality:** Code follows established patterns and conventions
3. **Testing:** Core functionality is tested and verified
4. **Documentation:** Code is properly documented with JavaDoc
5. **Integration:** Feature integrates with distributed MQTT system
6. **UI/UX:** User interface is intuitive and responsive
7. **Error Handling:** Proper error handling and user feedback
8. **Performance:** Acceptable performance under normal load

---

## Priority and Dependencies

**High Priority (MVP):**
- Stories 1.1, 2.1, 2.2, 3.1, 3.2, 3.4, 4.1, 5.2

**Medium Priority:**
- Stories 1.2, 2.3, 2.4, 3.3, 3.5, 4.2, 5.1, 6.1

**Low Priority (Nice to Have):**
- Stories 4.3, 5.3, 5.4, 6.2, 6.3, 6.4, T.1, T.2, T.3

**Dependencies:**
- Authentication must be completed before room management
- Room management must work before gameplay features
- MQTT communication is required for all distributed features
- UI components depend on underlying service implementations

---

*This document represents the complete set of user stories that guided the development of the PlanIT Poker distributed system for Assignment 5.*
