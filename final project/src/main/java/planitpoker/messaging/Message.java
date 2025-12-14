package planitpoker.messaging;

import planitpoker.util.JsonUtil;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Base message interface for all PlanIT Poker communications.
 * Implements core messaging contract for distributed system.
 * 
 * @author Luca Verweyen (@Lucalini)
 */
public interface Message {
    
    /**
     * Message types supported by the system
     */
    enum MessageType {
        CREATE_ROOM,
        JOIN_ROOM,
        LEAVE_ROOM,
        SUBMIT_ESTIMATE,
        REVEAL_CARDS,
        START_VOTING,
        END_VOTING,
        GAME_STATE_UPDATE,
        PLAYER_UPDATE,
        ERROR
    }
    
    /**
     * Get the type of this message
     * @return MessageType enum value
     */
    MessageType getType();
    
    /**
     * Get the sender ID of this message
     * @return String sender identifier
     */
    String getSenderId();
    
    /**
     * Get the room ID this message belongs to
     * @return String room identifier
     */
    String getRoomId();
    
    /**
     * Get the timestamp when this message was created
     * @return LocalDateTime timestamp
     */
    LocalDateTime getTimestamp();
    
    /**
     * Get the message payload data
     * @return Map containing message-specific data
     */
    Map<String, Object> getPayload();
    
    /**
     * Serialize this message to JSON string
     * @return JSON representation of the message
     */
    default String toJson() {
        return JsonUtil.toJson(this);
    }
    
    /**
     * Validate if this message is properly formed
     * @return true if message is valid, false otherwise
     */
    boolean isValid();
}
