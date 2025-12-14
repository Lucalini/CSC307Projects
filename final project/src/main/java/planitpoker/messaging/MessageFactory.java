package planitpoker.messaging;

import java.util.HashMap;
import java.util.Map;

/**
 * Factory class for creating different types of messages.
 * Implements Factory design pattern for message creation.
 * 
 * @author Luca Verweyen (@Lucalini)
 */
public class MessageFactory {
    
    /**
     * Create a room creation message
     * @param senderId The player creating the room
     * @param roomId The room identifier
     * @param roomName The display name for the room
     * @return GameMessage for room creation
     */
    public static Message createRoomMessage(String senderId, String roomId, String roomName) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("roomName", roomName);
        // Backwards-compatible: if moderatorName is unknown, omit it.
        return new GameMessage(Message.MessageType.CREATE_ROOM, senderId, roomId, payload);
    }

    /**
     * Create a room creation message including moderator display name (preferred)
     * @param senderId The player creating the room
     * @param roomId The room identifier
     * @param roomName The display name for the room
     * @param moderatorName The display name for the moderator/creator
     * @return GameMessage for room creation
     */
    public static Message createRoomMessage(String senderId, String roomId, String roomName, String moderatorName) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("roomName", roomName);
        payload.put("moderatorName", moderatorName);
        return new GameMessage(Message.MessageType.CREATE_ROOM, senderId, roomId, payload);
    }
    
    /**
     * Create a join room message
     * @param senderId The player joining the room
     * @param roomId The room identifier
     * @param playerName The display name of the player
     * @return GameMessage for joining room
     */
    public static Message createJoinRoomMessage(String senderId, String roomId, String playerName) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("playerName", playerName);
        return new GameMessage(Message.MessageType.JOIN_ROOM, senderId, roomId, payload);
    }
    
    /**
     * Create a leave room message
     * @param senderId The player leaving the room
     * @param roomId The room identifier
     * @param playerName The display name of the player
     * @return GameMessage for leaving room
     */
    public static Message createLeaveRoomMessage(String senderId, String roomId, String playerName) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("playerName", playerName);
        return new GameMessage(Message.MessageType.LEAVE_ROOM, senderId, roomId, payload);
    }
    
    /**
     * Create an estimate submission message
     * @param senderId The player submitting estimate
     * @param roomId The room identifier
     * @param story The story being estimated
     * @param estimate The estimate value
     * @return GameMessage for estimate submission
     */
    public static Message createEstimateMessage(String senderId, String roomId, String story, String estimate) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("story", story);
        payload.put("estimate", estimate);
        return new GameMessage(Message.MessageType.SUBMIT_ESTIMATE, senderId, roomId, payload);
    }
    
    /**
     * Create a reveal cards message
     * @param senderId The moderator revealing cards
     * @param roomId The room identifier
     * @param story The story being revealed
     * @param estimates Map of player estimates
     * @return GameMessage for revealing cards
     */
    public static Message createRevealMessage(String senderId, String roomId, String story, Map<String, String> estimates) {
        // Deprecated: REVEAL_CARDS is a command; estimates are produced by the engine and broadcast separately.
        Map<String, Object> payload = new HashMap<>();
        payload.put("story", story);
        return new GameMessage(Message.MessageType.REVEAL_CARDS, senderId, roomId, payload);
    }

    /**
     * Create a reveal cards command message (preferred)
     * @param senderId The moderator revealing cards
     * @param roomId The room identifier
     * @param story The story being revealed
     * @return GameMessage for revealing cards
     */
    public static Message createRevealMessage(String senderId, String roomId, String story) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("story", story);
        return new GameMessage(Message.MessageType.REVEAL_CARDS, senderId, roomId, payload);
    }
    
    /**
     * Create a start voting message
     * @param senderId The moderator starting voting
     * @param roomId The room identifier
     * @param story The story to vote on
     * @return GameMessage for starting voting
     */
    public static Message createStartVotingMessage(String senderId, String roomId, String story) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("story", story);
        return new GameMessage(Message.MessageType.START_VOTING, senderId, roomId, payload);
    }
    
    /**
     * Create an end voting message
     * @param senderId The moderator ending voting
     * @param roomId The room identifier
     * @param story The story voting ended for
     * @return GameMessage for ending voting
     */
    public static Message createEndVotingMessage(String senderId, String roomId, String story) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("story", story);
        return new GameMessage(Message.MessageType.END_VOTING, senderId, roomId, payload);
    }
    
    /**
     * Create a game state update message
     * @param senderId The sender of the update
     * @param roomId The room identifier
     * @param gameState The current game state data
     * @return GameMessage for game state update
     */
    public static Message createGameStateMessage(String senderId, String roomId, Map<String, Object> gameState) {
        return new GameMessage(Message.MessageType.GAME_STATE_UPDATE, senderId, roomId, gameState);
    }
    
    /**
     * Create an error message
     * @param senderId The sender of the error
     * @param roomId The room identifier
     * @param errorMessage The error description
     * @return GameMessage for error notification
     */
    public static Message createErrorMessage(String senderId, String roomId, String errorMessage) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("error", errorMessage);
        return new GameMessage(Message.MessageType.ERROR, senderId, roomId, payload);
    }
}
