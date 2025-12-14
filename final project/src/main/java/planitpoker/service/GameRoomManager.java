package planitpoker.service;

import planitpoker.game.GameObserver;
import planitpoker.game.GameState;
import planitpoker.game.PokerGameEngine;
import planitpoker.messaging.GameMessage;
import planitpoker.messaging.Message;
import planitpoker.messaging.MessageFactory;
import planitpoker.model.Player;
import planitpoker.network.MQTTBroker;
import planitpoker.util.JsonUtil;

import com.google.gson.JsonSyntaxException;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Manages multiple poker game rooms and their lifecycles.
 * Implements Singleton pattern for centralized room management.
 * 
 * @author Luca Verweyen (@Lucalini)
 */
public class GameRoomManager implements GameObserver, MQTTBroker.MessageListener {
    
    private static volatile GameRoomManager instance;
    private static final Object lock = new Object();
    
    private final Map<String, PokerGameEngine> activeRooms;
    private final Map<String, Set<String>> roomPlayerMappings;
    private final MQTTBroker broker;
    private final ScheduledExecutorService scheduler;
    
    // Room cleanup configuration
    private static final long CLEANUP_INTERVAL = 300000; // 5 minutes
    
    /**
     * Private constructor for Singleton pattern
     */
    private GameRoomManager() {
        this.activeRooms = new ConcurrentHashMap<>();
        this.roomPlayerMappings = new ConcurrentHashMap<>();
        this.broker = MQTTBroker.getInstance();
        this.scheduler = Executors.newScheduledThreadPool(2);
        
        // Start periodic cleanup of inactive rooms
        scheduler.scheduleAtFixedRate(this::cleanupInactiveRooms, 
                                    CLEANUP_INTERVAL, CLEANUP_INTERVAL, TimeUnit.MILLISECONDS);
    }
    
    /**
     * Get the singleton instance of GameRoomManager
     * @return GameRoomManager instance
     */
    public static GameRoomManager getInstance() {
        if (instance == null) {
            synchronized (lock) {
                if (instance == null) {
                    instance = new GameRoomManager();
                }
            }
        }
        return instance;
    }
    
    /**
     * Initialize the room manager
     * @throws Exception if initialization fails
     */
    public void initialize() throws Exception {
        broker.connect();
        broker.subscribeToGlobal(this);
    }
    
    /**
     * Shutdown the room manager
     */
    public void shutdown() {
        scheduler.shutdown();
        
        // Close all active rooms
        for (PokerGameEngine room : activeRooms.values()) {
            closeRoom(room.getRoomId(), room.getModerator().getPlayerId());
        }
        
        broker.disconnect();
    }
    
    /**
     * Create a new poker room
     * @param roomId The room identifier
     * @param roomName The room display name
     * @param moderator The room moderator
     * @return true if room was created successfully, false otherwise
     */
    public boolean createRoom(String roomId, String roomName, Player moderator) {
        if (activeRooms.containsKey(roomId)) {
            return false; // Room already exists
        }
        
        PokerGameEngine gameEngine = new PokerGameEngine(roomId, roomName, moderator);
        gameEngine.addObserver(this);
        
        activeRooms.put(roomId, gameEngine);
        roomPlayerMappings.put(roomId, ConcurrentHashMap.newKeySet());
        
        // Subscribe to room-specific messages
        broker.subscribeToRoom(roomId, this);
        
        System.out.println("Created room: " + roomId + " (" + roomName + ")");
        return true;
    }
    
    /**
     * Close a poker room
     * @param roomId The room identifier
     * @param moderatorId The ID of the player closing the room
     * @return true if room was closed successfully, false otherwise
     */
    public boolean closeRoom(String roomId, String moderatorId) {
        PokerGameEngine room = activeRooms.get(roomId);
        if (room == null || !room.getModerator().getPlayerId().equals(moderatorId)) {
            return false;
        }
        
        // Notify all players in the room
        Message closeMessage = MessageFactory.createGameStateMessage(
            moderatorId, roomId, Map.of("gameState", "CLOSED", "reason", "Room closed by moderator"));
        broker.publishToRoom(roomId, closeMessage);
        
        // Remove room and cleanup
        activeRooms.remove(roomId);
        roomPlayerMappings.remove(roomId);
        broker.unsubscribeFromRoom(roomId, this);
        
        System.out.println("Closed room: " + roomId);
        return true;
    }
    
    /**
     * Get a poker room by ID
     * @param roomId The room identifier
     * @return PokerGameEngine instance or null if not found
     */
    public PokerGameEngine getRoom(String roomId) {
        return activeRooms.get(roomId);
    }
    
    /**
     * Get all active rooms
     * @return Map of room IDs to PokerGameEngine instances
     */
    public Map<String, PokerGameEngine> getAllRooms() {
        return new HashMap<>(activeRooms);
    }
    
    /**
     * Join a player to a room
     * @param roomId The room identifier
     * @param player The player to add
     * @return true if player joined successfully, false otherwise
     */
    public boolean joinRoom(String roomId, Player player) {
        PokerGameEngine room = activeRooms.get(roomId);
        if (room == null) {
            return false;
        }
        
        boolean joined = room.addPlayer(player);
        if (joined) {
            roomPlayerMappings.computeIfAbsent(roomId, k -> ConcurrentHashMap.newKeySet())
                              .add(player.getPlayerId());
        }
        
        return joined;
    }
    
    /**
     * Remove a player from a room
     * @param roomId The room identifier
     * @param playerId The player ID to remove
     * @return true if player was removed successfully, false otherwise
     */
    public boolean leaveRoom(String roomId, String playerId) {
        PokerGameEngine room = activeRooms.get(roomId);
        if (room == null) {
            return false;
        }
        
        boolean removed = room.removePlayer(playerId);
        if (removed) {
            Set<String> mapping = roomPlayerMappings.get(roomId);
            if (mapping != null) {
                mapping.remove(playerId);
            }
            
            // Close room if no players left (except if moderator is still there)
            Set<String> remainingPlayers = roomPlayerMappings.get(roomId);
            if (remainingPlayers != null && (remainingPlayers.isEmpty() ||
                (remainingPlayers.size() == 1 && remainingPlayers.contains(room.getModerator().getPlayerId())))) {
                // Schedule room closure after 5 minutes of inactivity
                scheduler.schedule(() -> {
                    Set<String> stillThere = roomPlayerMappings.get(roomId);
                    PokerGameEngine stillRoom = activeRooms.get(roomId);
                    if (stillThere != null && stillRoom != null && stillThere.size() <= 1) {
                        closeRoom(roomId, stillRoom.getModerator().getPlayerId());
                    }
                }, 5, TimeUnit.MINUTES);
            }
        }
        
        return removed;
    }
    
    /**
     * Clean up inactive rooms
     */
    private void cleanupInactiveRooms() {
        List<String> roomsToClose = new ArrayList<>();
        
        for (Map.Entry<String, PokerGameEngine> entry : activeRooms.entrySet()) {
            PokerGameEngine room = entry.getValue();
            
            // Check if all players in the room are inactive
            boolean allInactive = room.getPlayers().stream()
                .allMatch(player -> !player.isConnected() || player.isInactive());
            
            if (allInactive) {
                roomsToClose.add(entry.getKey());
            }
        }
        
        // Close inactive rooms
        for (String roomId : roomsToClose) {
            PokerGameEngine room = activeRooms.get(roomId);
            if (room != null) {
                System.out.println("Auto-closing inactive room: " + roomId);
                closeRoom(roomId, room.getModerator().getPlayerId());
            }
        }
    }
    
    @Override
    public void onMessage(String topic, String jsonMessage) {
        // Handle global messages (room creation, discovery, etc.)
        if (topic.equals("planitpoker/global")) {
            handleGlobalMessage(jsonMessage);
        } else if (topic.startsWith("planitpoker/room/")) {
            // Extract room ID from topic
            String roomId = topic.substring("planitpoker/room/".length());
            handleRoomMessage(roomId, jsonMessage);
        }
    }
    
    /**
     * Handle global messages
     * @param jsonMessage The JSON message content
     */
    private void handleGlobalMessage(String jsonMessage) {
        try {
            GameMessage message = JsonUtil.fromJson(jsonMessage, GameMessage.class);
            
            System.out.println("Processing global message: " + message.getType());
            
            switch (message.getType()) {
                case CREATE_ROOM:
                    handleCreateRoomMessage(message);
                    break;
                case JOIN_ROOM:
                    handleJoinRoomMessage(message);
                    break;
                case LEAVE_ROOM:
                    handleLeaveRoomMessage(message);
                    break;
                default:
                    System.out.println("Unhandled global message type: " + message.getType());
            }
        } catch (JsonSyntaxException e) {
            System.err.println("Failed to parse global message: " + e.getMessage());
        }
    }
    
    /**
     * Handle room-specific messages
     * @param roomId The room identifier
     * @param jsonMessage The JSON message content
     */
    private void handleRoomMessage(String roomId, String jsonMessage) {
        PokerGameEngine room = activeRooms.get(roomId);
        if (room == null) {
            System.out.println("Received message for non-existent room: " + roomId);
            return;
        }
        
        try {
            GameMessage message = JsonUtil.fromJson(jsonMessage, GameMessage.class);
            
            System.out.println("Processing room message for " + roomId + ": " + message.getType());
            
            switch (message.getType()) {
                case START_VOTING:
                    String story = message.getStory();
                    if (story != null) {
                        room.startVoting(story, message.getSenderId());
                    }
                    break;
                case END_VOTING:
                    room.endVoting(message.getSenderId());
                    break;
                case SUBMIT_ESTIMATE:
                    String estimate = message.getEstimate();
                    if (estimate != null) {
                        room.submitEstimate(message.getSenderId(), estimate);
                    }
                    break;
                case REVEAL_CARDS:
                    room.revealCards(message.getSenderId());
                    break;
                case JOIN_ROOM:
                    // Handle player joining room
                    handlePlayerJoinRoom(roomId, message);
                    break;
                case LEAVE_ROOM:
                    // Handle player leaving room
                    handlePlayerLeaveRoom(roomId, message);
                    break;
                default:
                    System.out.println("Unhandled room message type: " + message.getType());
            }
        } catch (JsonSyntaxException e) {
            System.err.println("Failed to parse room message: " + e.getMessage());
        }
    }
    
    /**
     * Handle create room message from MQTT
     * @param message The create room message
     */
    private void handleCreateRoomMessage(GameMessage message) {
        String roomId = message.getRoomId();
        String roomName = message.getRoomName();
        String senderId = message.getSenderId();
        String moderatorName = (String) message.getPayload().get("moderatorName");
        
        // Don't create room if it already exists
        if (activeRooms.containsKey(roomId)) {
            return;
        }
        
        // Create a player object for the moderator
        if (moderatorName == null || moderatorName.isBlank()) {
            moderatorName = "Player-" + senderId.substring(0, Math.min(8, senderId.length()));
        }
        Player moderator = new Player(senderId, moderatorName);
        
        // Create the room
        createRoom(roomId, roomName, moderator);
        
        System.out.println("Room created via MQTT: " + roomId + " by " + senderId);
    }
    
    /**
     * Handle join room message from MQTT
     * @param message The join room message
     */
    private void handleJoinRoomMessage(GameMessage message) {
        String roomId = message.getRoomId();
        String senderId = message.getSenderId();
        String playerName = message.getPlayerName();
        
        if (playerName == null) {
            playerName = "Player-" + senderId.substring(0, 8);
        }
        
        Player player = new Player(senderId, playerName);
        joinRoom(roomId, player);
        
        System.out.println("Player joined via MQTT: " + playerName + " to room " + roomId);
    }
    
    /**
     * Handle leave room message from MQTT
     * @param message The leave room message
     */
    private void handleLeaveRoomMessage(GameMessage message) {
        String roomId = message.getRoomId();
        String senderId = message.getSenderId();
        
        leaveRoom(roomId, senderId);
        
        System.out.println("Player left via MQTT: " + senderId + " from room " + roomId);
    }
    
    /**
     * Handle player joining room via room-specific message
     * @param roomId The room ID
     * @param message The join message
     */
    private void handlePlayerJoinRoom(String roomId, GameMessage message) {
        String senderId = message.getSenderId();
        String playerName = message.getPlayerName();
        
        if (playerName == null) {
            playerName = "Player-" + senderId.substring(0, 8);
        }
        
        Player player = new Player(senderId, playerName);
        PokerGameEngine room = activeRooms.get(roomId);
        
        if (room != null) {
            room.addPlayer(player);
            System.out.println("Player " + playerName + " joined room " + roomId + " via room message");
        }
    }
    
    /**
     * Handle player leaving room via room-specific message
     * @param roomId The room ID
     * @param message The leave message
     */
    private void handlePlayerLeaveRoom(String roomId, GameMessage message) {
        String senderId = message.getSenderId();
        PokerGameEngine room = activeRooms.get(roomId);
        
        if (room != null) {
            room.removePlayer(senderId);
            System.out.println("Player " + senderId + " left room " + roomId + " via room message");
        }
    }
    
    // GameObserver implementation
    
    @Override
    public void onPlayerJoined(Player player) {
        System.out.println("Player joined: " + player.getPlayerName());
    }
    
    @Override
    public void onPlayerLeft(Player player) {
        System.out.println("Player left: " + player.getPlayerName());
    }
    
    @Override
    public void onVotingStarted(String story) {
        System.out.println("Voting started for story: " + story);
    }
    
    @Override
    public void onVotingEnded(String story) {
        System.out.println("Voting ended for story: " + story);
    }
    
    @Override
    public void onEstimateSubmitted(Player player, String story, String estimate) {
        System.out.println("Estimate submitted by " + player.getPlayerName() + " for '" + story + "': " + estimate);
    }
    
    @Override
    public void onCardsRevealed(String story, Map<String, String> estimates) {
        System.out.println("Cards revealed for story: " + story);
        estimates.forEach((playerName, estimate) -> 
            System.out.println("  " + playerName + ": " + estimate));
    }
    
    @Override
    public void onGameStateChanged(GameState newState, List<Player> players) {
        System.out.println("Game state changed to: " + newState + " (Players: " + players.size() + ")");
    }
    
    @Override
    public void onGameError(String errorMessage) {
        System.err.println("Game error: " + errorMessage);
    }
}
