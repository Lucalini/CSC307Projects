package planitpoker.messaging;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Abstract base implementation of Message interface.
 * Provides common functionality for all message types.
 * 
 * @author Luca Verweyen (@Lucalini)
 */
public abstract class AbstractMessage implements Message {
    
    protected final MessageType type;
    protected final String senderId;
    protected final String roomId;
    protected final LocalDateTime timestamp;
    protected final Map<String, Object> payload;
    
    /**
     * Constructor for AbstractMessage
     * @param type The message type
     * @param senderId The sender identifier
     * @param roomId The room identifier
     * @param payload The message payload data
     */
    protected AbstractMessage(MessageType type, String senderId, String roomId, Map<String, Object> payload) {
        this.type = type;
        this.senderId = senderId;
        this.roomId = roomId;
        this.timestamp = LocalDateTime.now();
        this.payload = payload;
    }
    
    @Override
    public MessageType getType() {
        return type;
    }
    
    @Override
    public String getSenderId() {
        return senderId;
    }
    
    @Override
    public String getRoomId() {
        return roomId;
    }
    
    @Override
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    @Override
    public Map<String, Object> getPayload() {
        return payload;
    }
    
    @Override
    public boolean isValid() {
        return type != null && 
               senderId != null && !senderId.trim().isEmpty() &&
               roomId != null && !roomId.trim().isEmpty() &&
               payload != null;
    }
}
