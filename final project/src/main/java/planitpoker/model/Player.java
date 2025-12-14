package planitpoker.model;

import java.util.Objects;

/**
 * Represents a player in the PlanIT Poker game.
 * Contains player information and current state.
 * 
 * @author Luca Verweyen (@Lucalini)
 */
public class Player {
    
    private final String playerId;
    private final String playerName;
    private String currentEstimate;
    private boolean hasVoted;
    private boolean isConnected;
    private long lastActivity;
    
    /**
     * Constructor for Player
     * @param playerId Unique identifier for the player
     * @param playerName Display name of the player
     */
    public Player(String playerId, String playerName) {
        this.playerId = Objects.requireNonNull(playerId, "Player ID cannot be null");
        this.playerName = Objects.requireNonNull(playerName, "Player name cannot be null");
        this.currentEstimate = null;
        this.hasVoted = false;
        this.isConnected = true;
        this.lastActivity = System.currentTimeMillis();
    }
    
    /**
     * Get the unique player identifier
     * @return Player ID
     */
    public String getPlayerId() {
        return playerId;
    }
    
    /**
     * Get the player's display name
     * @return Player name
     */
    public String getPlayerName() {
        return playerName;
    }
    
    /**
     * Get the player's current estimate
     * @return Current estimate or null if not voted
     */
    public String getCurrentEstimate() {
        return currentEstimate;
    }
    
    /**
     * Set the player's estimate
     * @param estimate The estimate value
     */
    public void setCurrentEstimate(String estimate) {
        this.currentEstimate = estimate;
        this.hasVoted = estimate != null;
        updateActivity();
    }
    
    /**
     * Check if the player has voted
     * @return true if player has voted, false otherwise
     */
    public boolean hasVoted() {
        return hasVoted;
    }
    
    /**
     * Check if the player is connected
     * @return true if connected, false otherwise
     */
    public boolean isConnected() {
        return isConnected;
    }
    
    /**
     * Set the player's connection status
     * @param connected Connection status
     */
    public void setConnected(boolean connected) {
        this.isConnected = connected;
        if (connected) {
            updateActivity();
        }
    }
    
    /**
     * Get the last activity timestamp
     * @return Last activity time in milliseconds
     */
    public long getLastActivity() {
        return lastActivity;
    }
    
    /**
     * Update the last activity timestamp
     */
    public void updateActivity() {
        this.lastActivity = System.currentTimeMillis();
    }
    
    /**
     * Reset the player's voting state
     */
    public void resetVote() {
        this.currentEstimate = null;
        this.hasVoted = false;
    }
    
    /**
     * Check if the player is inactive (no activity for 5 minutes)
     * @return true if inactive, false otherwise
     */
    public boolean isInactive() {
        return System.currentTimeMillis() - lastActivity > 300000; // 5 minutes
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Player player = (Player) o;
        return Objects.equals(playerId, player.playerId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(playerId);
    }
    
    @Override
    public String toString() {
        return String.format("Player{id='%s', name='%s', voted=%s, connected=%s}", 
                           playerId, playerName, hasVoted, isConnected);
    }
}
