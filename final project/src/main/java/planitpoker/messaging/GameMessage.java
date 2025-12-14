package planitpoker.messaging;

import java.util.Map;

/**
 * Concrete message implementation for game-related events.
 * Handles creating rooms, joining games, submitting estimates, etc.
 * 
 * @author Luca Verweyen (@Lucalini)
 */
public class GameMessage extends AbstractMessage {
    
    /**
     * Constructor for GameMessage
     * @param type The message type
     * @param senderId The sender identifier
     * @param roomId The room identifier
     * @param payload The message payload data
     */
    public GameMessage(MessageType type, String senderId, String roomId, Map<String, Object> payload) {
        super(type, senderId, roomId, payload);
    }
    
    /**
     * Get the story being estimated (if applicable)
     * @return Story name or null
     */
    public String getStory() {
        return (String) payload.get("story");
    }
    
    /**
     * Get the estimate value (if applicable)
     * @return Estimate value or null
     */
    public String getEstimate() {
        return (String) payload.get("estimate");
    }
    
    /**
     * Get the room name (if applicable)
     * @return Room name or null
     */
    public String getRoomName() {
        return (String) payload.get("roomName");
    }
    
    /**
     * Get the player name (if applicable)
     * @return Player name or null
     */
    public String getPlayerName() {
        return (String) payload.get("playerName");
    }
    
    @Override
    public boolean isValid() {
        if (!super.isValid()) {
            return false;
        }
        
        // Type-specific validation
        switch (type) {
            case CREATE_ROOM:
                return payload.containsKey("roomName");
            case JOIN_ROOM:
                return payload.containsKey("playerName");
            case SUBMIT_ESTIMATE:
                return payload.containsKey("estimate") && payload.containsKey("story");
            case START_VOTING:
            case END_VOTING:
            case REVEAL_CARDS:
                return payload.containsKey("story");
            default:
                return true;
        }
    }
}
