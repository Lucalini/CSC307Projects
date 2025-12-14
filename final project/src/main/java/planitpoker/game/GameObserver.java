package planitpoker.game;

import planitpoker.model.Player;
import java.util.List;
import java.util.Map;

/**
 * Observer interface for game state changes.
 * Implements Observer pattern for game event notifications.
 * 
 * @author Luca Verweyen (@Lucalini)
 */
public interface GameObserver {
    
    /**
     * Called when a player joins the game
     * @param player The player who joined
     */
    void onPlayerJoined(Player player);
    
    /**
     * Called when a player leaves the game
     * @param player The player who left
     */
    void onPlayerLeft(Player player);
    
    /**
     * Called when voting starts for a story
     * @param story The story being voted on
     */
    void onVotingStarted(String story);
    
    /**
     * Called when voting ends for a story
     * @param story The story that voting ended for
     */
    void onVotingEnded(String story);
    
    /**
     * Called when a player submits an estimate
     * @param player The player who submitted the estimate
     * @param story The story being estimated
     * @param estimate The estimate value
     */
    void onEstimateSubmitted(Player player, String story, String estimate);
    
    /**
     * Called when cards are revealed
     * @param story The story being revealed
     * @param estimates Map of player estimates
     */
    void onCardsRevealed(String story, Map<String, String> estimates);
    
    /**
     * Called when the game state changes
     * @param newState The new game state
     * @param players List of current players
     */
    void onGameStateChanged(GameState newState, List<Player> players);
    
    /**
     * Called when an error occurs in the game
     * @param errorMessage The error message
     */
    void onGameError(String errorMessage);
}
