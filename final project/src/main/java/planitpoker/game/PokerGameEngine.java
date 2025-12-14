package planitpoker.game;

import planitpoker.model.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Core game engine for PlanIT Poker implementing Observer pattern.
 * Manages game state, players, and voting logic.
 * 
 * @author Luca Verweyen (@Lucalini)
 */
public class PokerGameEngine {
    
    private final String roomId;
    private final String roomName;
    private final Player moderator;
    
    // Game state
    private GameState currentState;
    private String currentStory;
    private final Map<String, Player> players;
    private final Map<String, String> currentEstimates;
    private final Set<GameObserver> observers;
    
    // Configuration
    private final Set<String> allowedEstimates;
    private boolean autoReveal;
    private int maxPlayers;
    
    /**
     * Constructor for PokerGameEngine
     * @param roomId The room identifier
     * @param roomName The room display name
     * @param moderator The game moderator
     */
    public PokerGameEngine(String roomId, String roomName, Player moderator) {
        this.roomId = Objects.requireNonNull(roomId, "Room ID cannot be null");
        this.roomName = Objects.requireNonNull(roomName, "Room name cannot be null");
        this.moderator = Objects.requireNonNull(moderator, "Moderator cannot be null");
        
        this.currentState = GameState.WAITING;
        this.currentStory = null;
        this.players = new ConcurrentHashMap<>();
        this.currentEstimates = new ConcurrentHashMap<>();
        this.observers = new CopyOnWriteArraySet<>();
        
        // Default allowed estimates (Fibonacci sequence)
        this.allowedEstimates = new HashSet<>(Arrays.asList(
            "0", "1", "2", "3", "5", "8", "13", "21", "34", "55", "89", "?", "∞"
        ));
        this.autoReveal = false;
        this.maxPlayers = 20;
        
        // Add moderator as a player
        addPlayer(moderator);
    }
    
    /**
     * Add an observer to the game
     * @param observer The observer to add
     */
    public void addObserver(GameObserver observer) {
        observers.add(observer);
    }
    
    /**
     * Remove an observer from the game
     * @param observer The observer to remove
     */
    public void removeObserver(GameObserver observer) {
        observers.remove(observer);
    }
    
    /**
     * Add a player to the game
     * @param player The player to add
     * @return true if player was added successfully, false otherwise
     */
    public boolean addPlayer(Player player) {
        if (player == null || players.size() >= maxPlayers) {
            return false;
        }
        
        if (players.containsKey(player.getPlayerId())) {
            // Player reconnecting
            Player existingPlayer = players.get(player.getPlayerId());
            existingPlayer.setConnected(true);
            existingPlayer.updateActivity();
            notifyObservers(observer -> observer.onPlayerJoined(existingPlayer));
            return true;
        }
        
        players.put(player.getPlayerId(), player);
        notifyObservers(observer -> observer.onPlayerJoined(player));
        notifyGameStateChange();
        
        return true;
    }
    
    /**
     * Remove a player from the game
     * @param playerId The player ID to remove
     * @return true if player was removed successfully, false otherwise
     */
    public boolean removePlayer(String playerId) {
        Player player = players.get(playerId);
        if (player == null) {
            return false;
        }
        
        player.setConnected(false);
        currentEstimates.remove(playerId);
        
        notifyObservers(observer -> observer.onPlayerLeft(player));
        notifyGameStateChange();
        
        // If moderator leaves, pass moderation to another player
        if (moderator.getPlayerId().equals(playerId) && players.size() > 1) {
            // Find next connected player to be moderator
            // For simplicity, we'll keep the original moderator reference
            // In a full implementation, you'd handle moderator transfer
        }
        
        return true;
    }
    
    /**
     * Start voting on a story
     * @param story The story to vote on
     * @param moderatorId The ID of the player starting the vote
     * @return true if voting started successfully, false otherwise
     */
    public boolean startVoting(String story, String moderatorId) {
        if (!isModerator(moderatorId) || currentState == GameState.VOTING) {
            return false;
        }
        
        currentStory = story;
        currentState = GameState.VOTING;
        currentEstimates.clear();
        
        // Reset all player votes
        for (Player player : players.values()) {
            player.resetVote();
        }
        
        notifyObservers(observer -> observer.onVotingStarted(story));
        notifyGameStateChange();
        
        return true;
    }
    
    /**
     * End voting on the current story
     * @param moderatorId The ID of the player ending the vote
     * @return true if voting ended successfully, false otherwise
     */
    public boolean endVoting(String moderatorId) {
        if (!isModerator(moderatorId) || currentState != GameState.VOTING) {
            return false;
        }
        
        currentState = GameState.REVEALED;
        notifyObservers(observer -> observer.onVotingEnded(currentStory));
        notifyGameStateChange();
        
        return true;
    }
    
    /**
     * Submit an estimate for the current story
     * @param playerId The player submitting the estimate
     * @param estimate The estimate value
     * @return true if estimate was submitted successfully, false otherwise
     */
    public boolean submitEstimate(String playerId, String estimate) {
        if (currentState != GameState.VOTING || !players.containsKey(playerId)) {
            return false;
        }
        
        if (!allowedEstimates.contains(estimate)) {
            notifyObservers(observer -> observer.onGameError(
                "Invalid estimate: " + estimate + ". Allowed values: " + allowedEstimates));
            return false;
        }
        
        Player player = players.get(playerId);
        player.setCurrentEstimate(estimate);
        currentEstimates.put(playerId, estimate);
        
        notifyObservers(observer -> observer.onEstimateSubmitted(player, currentStory, estimate));
        
        // Auto-reveal if all connected players have voted
        if (autoReveal && allPlayersVoted()) {
            revealCards(moderator.getPlayerId());
        }
        
        return true;
    }
    
    /**
     * Reveal all cards
     * @param moderatorId The ID of the player revealing cards
     * @return true if cards were revealed successfully, false otherwise
     */
    public boolean revealCards(String moderatorId) {
        if (!isModerator(moderatorId) || currentState != GameState.VOTING) {
            return false;
        }
        
        currentState = GameState.REVEALED;
        
        // Create a copy of estimates with player names
        Map<String, String> revealedEstimates = new HashMap<>();
        for (Map.Entry<String, String> entry : currentEstimates.entrySet()) {
            Player player = players.get(entry.getKey());
            if (player != null) {
                revealedEstimates.put(player.getPlayerName(), entry.getValue());
            }
        }
        
        notifyObservers(observer -> observer.onCardsRevealed(currentStory, revealedEstimates));
        notifyGameStateChange();
        
        return true;
    }
    
    /**
     * Reset the game to waiting state
     * @param moderatorId The ID of the player resetting the game
     * @return true if game was reset successfully, false otherwise
     */
    public boolean resetGame(String moderatorId) {
        if (!isModerator(moderatorId)) {
            return false;
        }
        
        currentState = GameState.WAITING;
        currentStory = null;
        currentEstimates.clear();
        
        // Reset all player votes
        for (Player player : players.values()) {
            player.resetVote();
        }
        
        notifyGameStateChange();
        
        return true;
    }
    
    /**
     * Check if all connected players have voted
     * @return true if all players voted, false otherwise
     */
    private boolean allPlayersVoted() {
        long connectedPlayers = players.values().stream()
            .filter(Player::isConnected)
            .count();
        
        return currentEstimates.size() >= connectedPlayers && connectedPlayers > 0;
    }
    
    /**
     * Check if a player is the moderator
     * @param playerId The player ID to check
     * @return true if player is moderator, false otherwise
     */
    private boolean isModerator(String playerId) {
        return moderator.getPlayerId().equals(playerId);
    }
    
    /**
     * Notify all observers of a game state change
     */
    private void notifyGameStateChange() {
        List<Player> playerList = new ArrayList<>(players.values());
        notifyObservers(observer -> observer.onGameStateChanged(currentState, playerList));
    }
    
    /**
     * Notify all observers with the given action
     * @param action The action to perform on each observer
     */
    private void notifyObservers(ObserverAction action) {
        for (GameObserver observer : observers) {
            try {
                action.perform(observer);
            } catch (Exception e) {
                System.err.println("Error notifying observer: " + e.getMessage());
            }
        }
    }
    
    // Getters
    
    public String getRoomId() {
        return roomId;
    }
    
    public String getRoomName() {
        return roomName;
    }
    
    public Player getModerator() {
        return moderator;
    }
    
    public GameState getCurrentState() {
        return currentState;
    }
    
    public String getCurrentStory() {
        return currentStory;
    }
    
    public List<Player> getPlayers() {
        return new ArrayList<>(players.values());
    }
    
    public Map<String, String> getCurrentEstimates() {
        return new HashMap<>(currentEstimates);
    }
    
    public Set<String> getAllowedEstimates() {
        return new HashSet<>(allowedEstimates);
    }
    
    public boolean isAutoReveal() {
        return autoReveal;
    }
    
    public void setAutoReveal(boolean autoReveal) {
        this.autoReveal = autoReveal;
    }
    
    public int getMaxPlayers() {
        return maxPlayers;
    }
    
    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = Math.max(1, Math.min(maxPlayers, 50));
    }
    
    /**
     * Functional interface for observer actions
     */
    @FunctionalInterface
    private interface ObserverAction {
        void perform(GameObserver observer);
    }
}
