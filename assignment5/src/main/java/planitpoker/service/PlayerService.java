package planitpoker.service;

import com.google.gson.JsonSyntaxException;
import planitpoker.messaging.GameMessage;
import planitpoker.messaging.Message;
import planitpoker.messaging.MessageFactory;
import planitpoker.model.Player;
import planitpoker.network.MQTTBroker;
import planitpoker.util.JsonUtil;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service class managing player operations and MQTT communication.
 * Handles player lifecycle and message routing.
 * 
 * @author Luca Verweyen (@Lucalini)
 */
public class PlayerService implements MQTTBroker.MessageListener {
    
    private final Player currentPlayer;
    private final MQTTBroker broker;
    private final Map<String, PlayerServiceListener> listeners;
    private String currentRoomId;
    
    /**
     * Constructor for PlayerService
     * @param playerId The unique player identifier
     * @param playerName The display name of the player
     */
    public PlayerService(String playerId, String playerName) {
        this.currentPlayer = new Player(playerId, playerName);
        this.broker = MQTTBroker.getInstance();
        this.listeners = new ConcurrentHashMap<>();
        this.currentRoomId = null;
    }
    
    /**
     * Connect to the MQTT broker
     * @throws Exception if connection fails
     */
    public void connect() throws Exception {
        broker.connect();
        broker.subscribeToGlobal(this);
    }
    
    /**
     * Disconnect from the MQTT broker
     */
    public void disconnect() {
        if (currentRoomId != null) {
            leaveRoom();
        }
        broker.disconnect();
    }
    
    /**
     * Create a new game room
     * @param roomId The room identifier
     * @param roomName The display name for the room
     */
    public void createRoom(String roomId, String roomName) {
        if (currentRoomId != null) {
            leaveRoom();
        }
        
        currentRoomId = roomId;
        broker.subscribeToRoom(roomId, this);
        
        Message message = MessageFactory.createRoomMessage(
            currentPlayer.getPlayerId(), roomId, roomName);
        broker.publishToGlobal(message);
        
        notifyListeners("roomCreated", Map.of("roomId", roomId, "roomName", roomName));
    }
    
    /**
     * Join an existing game room
     * @param roomId The room identifier
     */
    public void joinRoom(String roomId) {
        if (currentRoomId != null) {
            leaveRoom();
        }
        
        currentRoomId = roomId;
        broker.subscribeToRoom(roomId, this);
        
        Message message = MessageFactory.createJoinRoomMessage(
            currentPlayer.getPlayerId(), roomId, currentPlayer.getPlayerName());
        broker.publishToRoom(roomId, message);
        
        notifyListeners("roomJoined", Map.of("roomId", roomId));
    }
    
    /**
     * Leave the current room
     */
    public void leaveRoom() {
        if (currentRoomId == null) {
            return;
        }
        
        Message message = MessageFactory.createLeaveRoomMessage(
            currentPlayer.getPlayerId(), currentRoomId, currentPlayer.getPlayerName());
        broker.publishToRoom(currentRoomId, message);
        
        broker.unsubscribeFromRoom(currentRoomId, this);
        
        String leftRoomId = currentRoomId;
        currentRoomId = null;
        
        notifyListeners("roomLeft", Map.of("roomId", leftRoomId));
    }
    
    /**
     * Submit an estimate for a story
     * @param story The story being estimated
     * @param estimate The estimate value
     */
    public void submitEstimate(String story, String estimate) {
        if (currentRoomId == null) {
            notifyListeners("error", Map.of("message", "Not in a room"));
            return;
        }
        
        currentPlayer.setCurrentEstimate(estimate);
        
        Message message = MessageFactory.createEstimateMessage(
            currentPlayer.getPlayerId(), currentRoomId, story, estimate);
        broker.publishToRoom(currentRoomId, message);
        
        notifyListeners("estimateSubmitted", Map.of("story", story, "estimate", estimate));
    }
    
    /**
     * Start voting on a story (moderator action)
     * @param story The story to vote on
     */
    public void startVoting(String story) {
        if (currentRoomId == null) {
            notifyListeners("error", Map.of("message", "Not in a room"));
            return;
        }
        
        Message message = MessageFactory.createStartVotingMessage(
            currentPlayer.getPlayerId(), currentRoomId, story);
        broker.publishToRoom(currentRoomId, message);
        
        notifyListeners("votingStarted", Map.of("story", story));
    }
    
    /**
     * End voting on a story (moderator action)
     * @param story The story voting ended for
     */
    public void endVoting(String story) {
        if (currentRoomId == null) {
            notifyListeners("error", Map.of("message", "Not in a room"));
            return;
        }
        
        Message message = MessageFactory.createEndVotingMessage(
            currentPlayer.getPlayerId(), currentRoomId, story);
        broker.publishToRoom(currentRoomId, message);
        
        notifyListeners("votingEnded", Map.of("story", story));
    }
    
    /**
     * Reveal all cards (moderator action)
     * @param story The story being revealed
     * @param estimates Map of player estimates
     */
    public void revealCards(String story, Map<String, String> estimates) {
        if (currentRoomId == null) {
            notifyListeners("error", Map.of("message", "Not in a room"));
            return;
        }
        
        Message message = MessageFactory.createRevealMessage(
            currentPlayer.getPlayerId(), currentRoomId, story, estimates);
        broker.publishToRoom(currentRoomId, message);
        
        notifyListeners("cardsRevealed", Map.of("story", story, "estimates", estimates));
    }
    
    /**
     * Get the current player
     * @return Current player instance
     */
    public Player getCurrentPlayer() {
        return currentPlayer;
    }
    
    /**
     * Get the current room ID
     * @return Current room ID or null if not in a room
     */
    public String getCurrentRoomId() {
        return currentRoomId;
    }
    
    /**
     * Add a service listener
     * @param name The listener name
     * @param listener The listener implementation
     */
    public void addListener(String name, PlayerServiceListener listener) {
        listeners.put(name, listener);
    }
    
    /**
     * Remove a service listener
     * @param name The listener name
     */
    public void removeListener(String name) {
        listeners.remove(name);
    }
    
    @Override
    public void onMessage(String topic, String jsonMessage) {
        try {
            Message message = JsonUtil.fromJson(jsonMessage, GameMessage.class);
            
            // Don't process our own messages
            if (currentPlayer.getPlayerId().equals(message.getSenderId())) {
                return;
            }
            
            currentPlayer.updateActivity();
            handleIncomingMessage(message);
            
        } catch (JsonSyntaxException e) {
            System.err.println("Failed to parse incoming message: " + e.getMessage());
        }
    }
    
    /**
     * Handle incoming messages from MQTT
     * @param message The received message
     */
    private void handleIncomingMessage(Message message) {
        Map<String, Object> eventData = Map.of(
            "message", message,
            "type", message.getType().toString(),
            "senderId", message.getSenderId(),
            "payload", message.getPayload()
        );
        
        switch (message.getType()) {
            case CREATE_ROOM:
                notifyListeners("roomCreatedByOther", eventData);
                break;
            case JOIN_ROOM:
                notifyListeners("playerJoined", eventData);
                break;
            case LEAVE_ROOM:
                notifyListeners("playerLeft", eventData);
                break;
            case SUBMIT_ESTIMATE:
                notifyListeners("estimateReceived", eventData);
                break;
            case START_VOTING:
                notifyListeners("votingStartedByModerator", eventData);
                break;
            case END_VOTING:
                notifyListeners("votingEndedByModerator", eventData);
                break;
            case REVEAL_CARDS:
                notifyListeners("cardsRevealedByModerator", eventData);
                break;
            case GAME_STATE_UPDATE:
                notifyListeners("gameStateUpdated", eventData);
                break;
            case ERROR:
                notifyListeners("errorReceived", eventData);
                break;
            default:
                System.out.println("Unknown message type: " + message.getType());
        }
    }
    
    /**
     * Notify all listeners of an event
     * @param eventType The event type
     * @param data The event data
     */
    private void notifyListeners(String eventType, Map<String, Object> data) {
        for (PlayerServiceListener listener : listeners.values()) {
            try {
                listener.onEvent(eventType, data);
            } catch (Exception e) {
                System.err.println("Error in service listener: " + e.getMessage());
            }
        }
    }
    
    /**
     * Interface for PlayerService event listeners
     */
    public interface PlayerServiceListener {
        void onEvent(String eventType, Map<String, Object> data);
    }
}
