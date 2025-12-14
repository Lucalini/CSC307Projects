package planitpoker.game;

/**
 * Enumeration of possible game states in PlanIT Poker.
 * 
 * @author Luca Verweyen (@Lucalini)
 */
public enum GameState {
    /**
     * Game room is created but no voting is in progress
     */
    WAITING,
    
    /**
     * Players are currently voting on a story
     */
    VOTING,
    
    /**
     * Voting has ended and cards are revealed
     */
    REVEALED,
    
    /**
     * Game is paused or inactive
     */
    PAUSED,
    
    /**
     * Game room is closed
     */
    CLOSED
}
