# PlanIT Poker (Mimic) - UML Class Diagram

## Final Project - CSC 307
**Author:** Luca Verweyen (@Lucalini)  
**Last Updated:** December 2025

## Overview

This document provides a comprehensive UML class diagram for the distributed PlanIT Poker system, showing all classes, relationships, and design patterns implemented in the solution.

---

## Class Diagram (Mermaid)

```mermaid
classDiagram
direction LR

class Main {
  +main(String[] args)
}

class MainFrame {
  -CardLayout cardLayout
  -JPanel mainPanel
  -LoginPanel loginPanel
  -LobbyPanel lobbyPanel
  -GamePanel gamePanel
  -PlayerService playerService
  -GameRoomManager roomManager
  +showLoginPanel()
  +showLobbyPanel()
  +showGamePanel()
  +onLoginSuccess(String name)
  +getPlayerService() PlayerService
  +getRoomManager() GameRoomManager
}

class LoginPanel {
  -MainFrame mainFrame
  +attemptLogin()
  +reset()
}

class LobbyPanel {
  -MainFrame mainFrame
  -PlayerService playerService
  -GameRoomManager roomManager
  +setPlayerService(PlayerService)
  +refreshRoomList()
}

class GamePanel {
  -MainFrame mainFrame
  -PlayerService playerService
  -GameRoomManager roomManager
  +setPlayerService(PlayerService)
  +refreshGameState()
}

class PlayerService {
  -Player currentPlayer
  -MQTTBroker broker
  -String currentRoomId
  +connect()
  +disconnect()
  +createRoom(String roomId, String roomName)
  +joinRoom(String roomId)
  +leaveRoom()
  +startVoting(String story)
  +submitEstimate(String story, String estimate)
  +endVoting(String story)
  +revealCards(String story)
}

class GameRoomManager {
  -Map~String,PokerGameEngine~ activeRooms
  -MQTTBroker broker
  +initialize()
  +shutdown()
  +createRoom(String roomId, String roomName, Player moderator) boolean
  +joinRoom(String roomId, Player player) boolean
  +leaveRoom(String roomId, String playerId) boolean
  +closeRoom(String roomId, String moderatorId) boolean
  +getAllRooms() Map
}

class MQTTBroker {
  +getInstance() MQTTBroker
  +connect()
  +disconnect()
  +subscribeToGlobal(MessageListener)
  +subscribeToRoom(String roomId, MessageListener)
  +publishToGlobal(Message)
  +publishToRoom(String roomId, Message)
}

class PokerGameEngine {
  -GameState currentState
  -String currentStory
  -Map~String,Player~ players
  -Map~String,String~ currentEstimates
  +addObserver(GameObserver)
  +addPlayer(Player) boolean
  +removePlayer(String playerId) boolean
  +startVoting(String story, String moderatorId) boolean
  +submitEstimate(String playerId, String estimate) boolean
  +revealCards(String moderatorId) boolean
}

class Player {
  -String playerId
  -String playerName
  -String currentEstimate
  -boolean hasVoted
  -boolean isConnected
  +setCurrentEstimate(String)
  +resetVote()
  +updateActivity()
}

class GameState {
  <<enumeration>>
  WAITING
  VOTING
  REVEALED
  PAUSED
  CLOSED
}

class Message {
  <<interface>>
  +getType()
  +getSenderId()
  +getRoomId()
  +getTimestamp()
  +getPayload()
  +toJson()
  +isValid()
}

class AbstractMessage {
  <<abstract>>
  #MessageType type
  #String senderId
  #String roomId
  #LocalDateTime timestamp
  #Map payload
}

class GameMessage {
  +getStory()
  +getEstimate()
  +getRoomName()
  +getPlayerName()
  +isValid()
}

class MessageFactory {
  <<utility>>
  +createRoomMessage(...)
  +createJoinRoomMessage(...)
  +createEstimateMessage(...)
  +createStartVotingMessage(...)
  +createRevealMessage(...)
}

class GameObserver {
  <<interface>>
  +onPlayerJoined(Player)
  +onPlayerLeft(Player)
  +onVotingStarted(String)
  +onVotingEnded(String)
  +onEstimateSubmitted(Player,String,String)
  +onCardsRevealed(String,Map)
  +onGameStateChanged(GameState,List)
  +onGameError(String)
}

class JsonUtil {
  <<utility>>
  +toJson(Object) String
  +fromJson(String, Class) T
}

Main --> MainFrame
MainFrame *-- LoginPanel
MainFrame *-- LobbyPanel
MainFrame *-- GamePanel
MainFrame o-- PlayerService
MainFrame o-- GameRoomManager

LobbyPanel ..> PlayerService
LobbyPanel ..> GameRoomManager
GamePanel ..> PlayerService
GamePanel ..> GameRoomManager

PlayerService o-- Player
PlayerService ..> MQTTBroker
GameRoomManager ..> MQTTBroker
GameRoomManager o-- PokerGameEngine

PokerGameEngine --> GameState
PokerGameEngine o-- Player
PokerGameEngine ..> GameObserver

AbstractMessage ..|> Message
GameMessage --|> AbstractMessage
MessageFactory ..> GameMessage
MessageFactory ..> Message
Message ..> JsonUtil
```

---

## Class Diagram (Text Representation)

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                           PlanIT Poker - UML Class Diagram                     │
├─────────────────────────────────────────────────────────────────────────────────┤
│                                                                                 │
│  ┌─────────────────────┐                    ┌─────────────────────┐            │
│  │     <<interface>>   │                    │     <<interface>>   │            │
│  │      Message        │◄──────────────────┤    GameObserver     │            │
│  ├─────────────────────┤                    ├─────────────────────┤            │
│  │ +getType(): Type    │                    │ +onPlayerJoined()   │            │
│  │ +getSenderId(): Str │                    │ +onPlayerLeft()     │            │
│  │ +getRoomId(): Str   │                    │ +onVotingStarted()  │            │
│  │ +getTimestamp(): DT │                    │ +onVotingEnded()    │            │
│  │ +getPayload(): Map  │                    │ +onEstimateSubmit() │            │
│  │ +toJson(): String   │                    │ +onCardsRevealed()  │            │
│  │ +isValid(): boolean │                    │ +onGameStateChang() │            │
│  └─────────────────────┘                    │ +onGameError()      │            │
│            △                                └─────────────────────┘            │
│            │                                          △                        │
│  ┌─────────────────────┐                              │                        │
│  │   AbstractMessage   │                              │                        │
│  ├─────────────────────┤                              │                        │
│  │ #type: MessageType  │                              │                        │
│  │ #senderId: String   │                              │                        │
│  │ #roomId: String     │                              │                        │
│  │ #timestamp: LocalDT │                              │                        │
│  │ #payload: Map       │                              │                        │
│  └─────────────────────┘                              │                        │
│            △                                          │                        │
│            │                                          │                        │
│  ┌─────────────────────┐                    ┌─────────────────────┐            │
│  │     GameMessage     │                    │  PokerGameEngine    │            │
│  ├─────────────────────┤                    ├─────────────────────┤            │
│  │ +getStory(): String │                    │ -roomId: String     │            │
│  │ +getEstimate(): Str │                    │ -roomName: String   │            │
│  │ +getRoomName(): Str │                    │ -moderator: Player  │            │
│  │ +getPlayerName():St │                    │ -currentState: State│            │
│  │ +isValid(): boolean │                    │ -currentStory: Str  │            │
│  └─────────────────────┘                    │ -players: Map       │            │
│            △                                │ -estimates: Map     │            │
│            │                                │ -observers: Set     │            │
│            │                                ├─────────────────────┤            │
│  ┌─────────────────────┐                    │ +addObserver()      │            │
│  │   MessageFactory    │                    │ +removeObserver()   │            │
│  │   <<Singleton>>     │                    │ +addPlayer()        │            │
│  ├─────────────────────┤                    │ +removePlayer()     │            │
│  │ +createRoomMsg()    │                    │ +startVoting()      │            │
│  │ +createJoinMsg()    │                    │ +endVoting()        │            │
│  │ +createLeaveMsg()   │                    │ +submitEstimate()   │            │
│  │ +createEstimateMsg()│                    │ +revealCards()      │            │
│  │ +createRevealMsg()  │                    │ +resetGame()        │            │
│  │ +createStartMsg()   │                    └─────────────────────┘            │
│  │ +createEndMsg()     │                              │                        │
│  │ +createStateMsg()   │                              │ observes               │
│  │ +createErrorMsg()   │                              ▼                        │
│  └─────────────────────┘                    ┌─────────────────────┐            │
│                                             │  GameRoomManager    │            │
│                                             │   <<Singleton>>     │            │
│  ┌─────────────────────┐                    ├─────────────────────┤            │
│  │      Player         │                    │ -activeRooms: Map   │            │
│  ├─────────────────────┤                    │ -roomPlayerMap: Map │            │
│  │ -playerId: String   │                    │ -broker: MQTTBroker │            │
│  │ -playerName: String │                    │ -scheduler: Exec    │            │
│  │ -currentEst: String │                    ├─────────────────────┤            │
│  │ -hasVoted: boolean  │                    │ +getInstance()      │            │
│  │ -isConnected: bool  │                    │ +initialize()       │            │
│  │ -lastActivity: long │                    │ +shutdown()         │            │
│  ├─────────────────────┤                    │ +createRoom()       │            │
│  │ +setCurrentEst()    │                    │ +closeRoom()        │            │
│  │ +hasVoted()         │                    │ +getRoom()          │            │
│  │ +isConnected()      │                    │ +getAllRooms()      │            │
│  │ +setConnected()     │                    │ +joinRoom()         │            │
│  │ +updateActivity()   │                    │ +leaveRoom()        │            │
│  │ +resetVote()        │                    │ +onMessage()        │            │
│  │ +isInactive()       │                    └─────────────────────┘            │
│  └─────────────────────┘                              │                        │
│            │                                          │ manages                │
│            │ used by                                  ▼                        │
│            ▼                              ┌─────────────────────┐              │
│  ┌─────────────────────┐                  │    PlayerService    │              │
│  │   PlayerService     │                  ├─────────────────────┤              │
│  ├─────────────────────┤                  │ -currentPlayer: Plyr│              │
│  │ -currentPlayer: Plyr│                  │ -broker: MQTTBroker │              │
│  │ -broker: MQTTBroker │                  │ -gson: Gson         │              │
│  │ -gson: Gson         │                  │ -listeners: Map     │              │
│  │ -listeners: Map     │                  │ -currentRoomId: Str │              │
│  │ -currentRoomId: Str │                  ├─────────────────────┤              │
│  ├─────────────────────┤                  │ +connect()          │              │
│  │ +connect()          │                  │ +disconnect()       │              │
│  │ +disconnect()       │                  │ +createRoom()       │              │
│  │ +createRoom()       │                  │ +joinRoom()         │              │
│  │ +joinRoom()         │                  │ +leaveRoom()        │              │
│  │ +leaveRoom()        │                  │ +submitEstimate()   │              │
│  │ +submitEstimate()   │                  │ +startVoting()      │              │
│  │ +startVoting()      │                  │ +endVoting()        │              │
│  │ +endVoting()        │                  │ +revealCards()      │              │
│  │ +revealCards()      │                  │ +onMessage()        │              │
│  │ +onMessage()        │                  └─────────────────────┘              │
│  └─────────────────────┘                              │                        │
│            │                                          │ uses                   │
│            │ uses                                     ▼                        │
│            ▼                              ┌─────────────────────┐              │
│  ┌─────────────────────┐                  │    MQTTBroker       │              │
│  │    MQTTBroker       │                  │   <<Singleton>>     │              │
│  │   <<Singleton>>     │                  ├─────────────────────┤              │
│  ├─────────────────────┤                  │ -client: MqttClient │              │
│  │ -client: MqttClient │                  │ -listeners: Map     │              │
│  │ -listeners: Map     │                  │ -subscribedTop: Set │              │
│  │ -subscribedTop: Set │                  │ -clientId: String   │              │
│  │ -clientId: String   │                  ├─────────────────────┤              │
│  ├─────────────────────┤                  │ +getInstance()      │              │
│  │ +getInstance()      │                  │ +connect()          │              │
│  │ +connect()          │                  │ +disconnect()       │              │
│  │ +disconnect()       │                  │ +subscribeToRoom()  │              │
│  │ +subscribeToRoom()  │                  │ +subscribeToGlobal()│              │
│  │ +subscribeToGlobal()│                  │ +unsubscribeFrom()  │              │
│  │ +unsubscribeFrom()  │                  │ +publishToRoom()    │              │
│  │ +publishToRoom()    │                  │ +publishToGlobal()  │              │
│  │ +publishToGlobal()  │                  │ +isConnected()      │              │
│  │ +isConnected()      │                  └─────────────────────┘              │
│  └─────────────────────┘                                                       │
│                                                                                 │
│  ┌─────────────────────┐     ┌─────────────────────┐     ┌─────────────────────┐│
│  │     MainFrame       │     │    LoginPanel       │     │    LobbyPanel       ││
│  ├─────────────────────┤     ├─────────────────────┤     ├─────────────────────┤│
│  │ -cardLayout: CardLay│     │ -mainFrame: MainFr  │     │ -mainFrame: MainFr  ││
│  │ -mainPanel: JPanel  │     │ -playerNameField:JTF│     │ -playerService: PS  ││
│  │ -loginPanel: LoginP │     │ -loginButton: JBtn  │     │ -roomManager: GRM   ││
│  │ -lobbyPanel: LobbyP │     │ -statusLabel: JLbl  │     │ -roomTable: JTable  ││
│  │ -gamePanel: GameP   │     ├─────────────────────┤     │ -roomTableModel: DTM││
│  │ -playerService: PS  │     │ +attemptLogin()     │     │ -createRoomBtn: JBtn││
│  │ -roomManager: GRM   │     │ +showError()        │     │ -joinRoomBtn: JBtn  ││
│  ├─────────────────────┤     │ +reset()            │     │ -refreshBtn: JBtn   ││
│  │ +showLoginPanel()   │     └─────────────────────┘     │ -roomNameField: JTF ││
│  │ +showLobbyPanel()   │                                 ├─────────────────────┤│
│  │ +showGamePanel()    │                                 │ +setPlayerService() ││
│  │ +onLoginSuccess()   │                                 │ +refreshRoomList()  ││
│  │ +getPlayerService() │                                 │ +createRoom()       ││
│  │ +getRoomManager()   │                                 │ +joinSelectedRoom() ││
│  │ +main()             │                                 └─────────────────────┘│
│  └─────────────────────┘                                                        │
│            │                                                                    │
│            │ manages                                                            │
│            ▼                                                                    │
│  ┌─────────────────────┐                                                       │
│  │     GamePanel       │                                                       │
│  ├─────────────────────┤                                                       │
│  │ -mainFrame: MainFr  │                                                       │
│  │ -playerService: PS  │                                                       │
│  │ -roomManager: GRM   │                                                       │
│  │ -roomInfoLabel: JLbl│                                                       │
│  │ -currentStoryLbl:JL │                                                       │
│  │ -gameStateLabel: JL │                                                       │
│  │ -playersArea: JTA   │                                                       │
│  │ -estimateButtons: JP│                                                       │
│  │ -storyField: JTF    │                                                       │
│  │ -startVotingBtn: JB │                                                       │
│  │ -endVotingBtn: JBtn │                                                       │
│  │ -revealCardsBtn: JB │                                                       │
│  │ -leaveRoomBtn: JBtn │                                                       │
│  │ -resultsArea: JTA   │                                                       │
│  │ -selectedEst: String│                                                       │
│  ├─────────────────────┤                                                       │
│  │ +setPlayerService() │                                                       │
│  │ +selectEstimate()   │                                                       │
│  │ +startVoting()      │                                                       │
│  │ +endVoting()        │                                                       │
│  │ +revealCards()      │                                                       │
│  │ +leaveRoom()        │                                                       │
│  │ +refreshGameState() │                                                       │
│  └─────────────────────┘                                                       │
│                                                                                 │
│  ┌─────────────────────┐                                                       │
│  │     GameState       │                                                       │
│  │    <<enumeration>>  │                                                       │
│  ├─────────────────────┤                                                       │
│  │ WAITING             │                                                       │
│  │ VOTING              │                                                       │
│  │ REVEALED            │                                                       │
│  │ PAUSED              │                                                       │
│  │ CLOSED              │                                                       │
│  └─────────────────────┘                                                       │
│                                                                                 │
└─────────────────────────────────────────────────────────────────────────────────┘
```

---

## Design Patterns Implemented

### 1. Observer Pattern
**Location:** `GameObserver` interface and `PokerGameEngine` class  
**Purpose:** Allows UI components to receive automatic notifications when game state changes  
**Implementation:**
- `GameObserver` interface defines callback methods for different game events
- `PokerGameEngine` maintains a list of observers and notifies them of state changes
- UI components implement `GameObserver` to receive real-time updates
- Decouples game logic from UI presentation

### 2. Factory Pattern
**Location:** `MessageFactory` class  
**Purpose:** Provides centralized, type-safe creation of different message types  
**Implementation:**
- Static factory methods for each message type
- Consistent message structure and validation
- Encapsulates message creation complexity
- Easy to extend with new message types

### 3. Singleton Pattern
**Location:** `MQTTBroker` and `GameRoomManager` classes  
**Purpose:** Ensures single instance of critical shared resources  
**Implementation:**
- Thread-safe double-checked locking pattern
- Private constructors prevent external instantiation
- Global access point through `getInstance()` method
- Manages shared resources like MQTT connections and room state

### 4. Template Method Pattern (Partial)
**Location:** `AbstractMessage` class  
**Purpose:** Provides common message functionality while allowing specialization  
**Implementation:**
- Abstract base class with common message properties
- Concrete implementations provide specific validation logic
- Shared JSON serialization behavior

---

## Key Relationships

### Aggregation Relationships
- `PokerGameEngine` aggregates `Player` objects
- `GameRoomManager` aggregates `PokerGameEngine` instances
- `PlayerService` aggregates a single `Player` and uses `MQTTBroker`
- UI panels aggregate service references

### Composition Relationships
- `MainFrame` composes UI panels (`LoginPanel`, `LobbyPanel`, `GamePanel`)
- `PokerGameEngine` composes game state and estimates collections

### Dependency Relationships
- All UI components depend on service interfaces
- Service classes depend on messaging infrastructure
- Game engine depends on observer pattern for notifications

### Inheritance Relationships
- `GameMessage` extends `AbstractMessage`
- `AbstractMessage` implements `Message` interface
- UI panels extend Swing components

---

## Package Structure

```
planitpoker/
├── messaging/
│   ├── Message (interface)
│   ├── AbstractMessage
│   ├── GameMessage
│   └── MessageFactory
├── network/
│   └── MQTTBroker
├── model/
│   └── Player
├── game/
│   ├── GameObserver (interface)
│   ├── GameState (enum)
│   └── PokerGameEngine
├── service/
│   ├── PlayerService
│   └── GameRoomManager
└── ui/
    ├── MainFrame
    ├── LoginPanel
    ├── LobbyPanel
    └── GamePanel
```

---

## Class Responsibilities

### Core Domain Classes

**Player**
- Represents a participant in the planning session
- Maintains player state (name, estimates, connection status)
- Tracks voting activity and last activity timestamp

**PokerGameEngine**
- Core game logic and state management
- Implements Observer pattern for state notifications
- Manages voting rounds, estimates, and game flow
- Enforces game rules and validation

**GameState (Enum)**
- Defines possible game states (WAITING, VOTING, REVEALED, PAUSED, CLOSED)
- Type-safe state management

### Messaging System

**Message (Interface)**
- Defines contract for all system messages
- Provides JSON serialization capability
- Message validation and type safety

**AbstractMessage**
- Common implementation for all message types
- Shared properties (timestamp, sender, payload)
- Base validation logic

**GameMessage**
- Concrete message implementation for game events
- Type-specific validation and accessors
- Payload interpretation for different message types

**MessageFactory**
- Factory pattern implementation for message creation
- Type-safe message construction
- Centralized message creation logic

### Network Infrastructure

**MQTTBroker**
- Singleton pattern for MQTT communication
- Connection management and automatic reconnection
- Topic subscription and message publishing
- Thread-safe broker operations

### Service Layer

**PlayerService**
- Player-centric operations and communication
- MQTT message handling for player actions
- Event listener management for UI updates
- Bridge between UI and network layer

**GameRoomManager**
- Singleton pattern for centralized room management
- Room lifecycle management (create, join, leave, close)
- Player-to-room mapping and cleanup
- Observer pattern implementation for room events

### User Interface

**MainFrame**
- Main application window and navigation controller
- Service initialization and lifecycle management
- Panel switching and application flow control

**LoginPanel**
- User authentication and connection establishment
- Input validation and error handling
- Player identification setup

**LobbyPanel**
- Room discovery and management interface
- Real-time room list updates
- Room creation and joining functionality

**GamePanel**
- Main game interface for planning poker sessions
- Real-time game state display and updates
- Estimate submission and voting controls
- Results display and session management

---

## Design Principles Applied

### SOLID Principles

**Single Responsibility Principle (SRP)**
- Each class has a single, well-defined responsibility
- Message classes handle only message-related concerns
- UI classes focus solely on presentation logic
- Service classes manage only business logic

**Open/Closed Principle (OCP)**
- Message system is open for extension (new message types)
- Observer pattern allows adding new observers without modifying existing code
- Factory pattern enables new message types without changing existing code

**Liskov Substitution Principle (LSP)**
- All `Message` implementations can be used interchangeably
- `GameObserver` implementations can be substituted without issues

**Interface Segregation Principle (ISP)**
- Focused interfaces (`Message`, `GameObserver`)
- Clients depend only on methods they use
- No fat interfaces with unnecessary methods

**Dependency Inversion Principle (DIP)**
- High-level modules depend on abstractions (interfaces)
- UI depends on service interfaces, not concrete implementations
- Service layer depends on message interfaces

### Additional Design Principles

**Don't Repeat Yourself (DRY)**
- Common message functionality in `AbstractMessage`
- Shared UI patterns across panels
- Centralized configuration and constants

**Separation of Concerns**
- Clear separation between UI, business logic, and network layers
- Game logic isolated from presentation concerns
- Message handling separated from UI updates

**Composition Over Inheritance**
- Services composed of multiple collaborating objects
- UI components aggregate service references
- Minimal inheritance hierarchy

---

## Distributed Architecture Considerations

### Event-Driven Architecture
- MQTT enables event-driven communication
- Loose coupling between distributed components
- Asynchronous message handling

### Scalability Patterns
- Stateless service design where possible
- Centralized state management through game engine
- Efficient resource cleanup and management

### Fault Tolerance
- Automatic MQTT reconnection
- Graceful handling of network failures
- Player timeout and cleanup mechanisms

### Consistency
- Centralized game state management
- Atomic state transitions
- Event ordering through MQTT broker

---

*This UML class diagram represents the complete architecture of the distributed PlanIT Poker system, showing the relationships between all components and the design patterns implemented throughout the solution.*
