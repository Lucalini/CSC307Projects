package assignment4;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * T5DataRepository - Game state management and data repository class
 * 
 * Responsibilities:
 * - Manages centralized game state storage
 * - Provides thread-safe access to game data
 * - Handles data synchronization between components
 * - Maintains game history and statistics
 * - Provides data validation and consistency checks
 * 
 * Table: 5
 * Author: Luca Verweyen
 * 
 * @author @Lucalini
 * @version 1.0
 */
public class T5DataRepository {
    
    // Game state storage
    private Map<String, Object> gameData;
    private Map<String, Long> dataTimestamps;
    private List<GameEvent> gameHistory;
    private GameStatistics statistics;
    
    // Thread safety
    private final Object lock = new Object();
    
    // Data keys
    public static final String KEY_BALL_STATE = "ball_state";
    public static final String KEY_PLAYER1_SCORE = "player1_score";
    public static final String KEY_PLAYER2_SCORE = "player2_score";
    public static final String KEY_GAME_RUNNING = "game_running";
    public static final String KEY_GAME_PAUSED = "game_paused";
    public static final String KEY_PLAYER1_PADDLE_Y = "player1_paddle_y";
    public static final String KEY_PLAYER2_PADDLE_Y = "player2_paddle_y";
    public static final String KEY_GAME_START_TIME = "game_start_time";
    public static final String KEY_LAST_SCORE_TIME = "last_score_time";
    public static final String KEY_WINNER = "winner";
    
    /**
     * Constructor for T5DataRepository
     */
    public T5DataRepository() {
        this.gameData = new ConcurrentHashMap<>();
        this.dataTimestamps = new ConcurrentHashMap<>();
        this.gameHistory = new CopyOnWriteArrayList<>();
        this.statistics = new GameStatistics();
        
        initializeDefaultData();
    }
    
    /**
     * Initializes default game data
     */
    private void initializeDefaultData() {
        synchronized (lock) {
            gameData.put(KEY_PLAYER1_SCORE, 0);
            gameData.put(KEY_PLAYER2_SCORE, 0);
            gameData.put(KEY_GAME_RUNNING, false);
            gameData.put(KEY_GAME_PAUSED, false);
            gameData.put(KEY_PLAYER1_PADDLE_Y, 300.0);
            gameData.put(KEY_PLAYER2_PADDLE_Y, 300.0);
            gameData.put(KEY_GAME_START_TIME, 0L);
            gameData.put(KEY_LAST_SCORE_TIME, 0L);
            gameData.put(KEY_WINNER, null);
            
            // Initialize timestamps
            long currentTime = System.currentTimeMillis();
            for (String key : gameData.keySet()) {
                dataTimestamps.put(key, currentTime);
            }
        }
    }
    
    /**
     * Stores a value in the repository
     * @param key Data key
     * @param value Data value
     */
    public void put(String key, Object value) {
        synchronized (lock) {
            gameData.put(key, value);
            dataTimestamps.put(key, System.currentTimeMillis());
            
            // Log the change
            logDataChange(key, value);
        }
    }
    
    /**
     * Retrieves a value from the repository
     * @param key Data key
     * @return Data value or null if not found
     */
    public Object get(String key) {
        synchronized (lock) {
            return gameData.get(key);
        }
    }
    
    /**
     * Retrieves a value with type safety
     * @param key Data key
     * @param type Expected type
     * @return Data value or null if not found or wrong type
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> type) {
        synchronized (lock) {
            Object value = gameData.get(key);
            if (value != null && type.isAssignableFrom(value.getClass())) {
                return (T) value;
            }
            return null;
        }
    }
    
    /**
     * Retrieves an integer value
     * @param key Data key
     * @param defaultValue Default value if not found
     * @return Integer value
     */
    public int getInt(String key, int defaultValue) {
        Object value = get(key);
        if (value instanceof Integer) {
            return (Integer) value;
        } else if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return defaultValue;
    }
    
    /**
     * Retrieves a double value
     * @param key Data key
     * @param defaultValue Default value if not found
     * @return Double value
     */
    public double getDouble(String key, double defaultValue) {
        Object value = get(key);
        if (value instanceof Double) {
            return (Double) value;
        } else if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return defaultValue;
    }
    
    /**
     * Retrieves a boolean value
     * @param key Data key
     * @param defaultValue Default value if not found
     * @return Boolean value
     */
    public boolean getBoolean(String key, boolean defaultValue) {
        Object value = get(key);
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return defaultValue;
    }
    
    /**
     * Retrieves a string value
     * @param key Data key
     * @param defaultValue Default value if not found
     * @return String value
     */
    public String getString(String key, String defaultValue) {
        Object value = get(key);
        if (value instanceof String) {
            return (String) value;
        } else if (value != null) {
            return value.toString();
        }
        return defaultValue;
    }
    
    /**
     * Checks if a key exists in the repository
     * @param key Data key
     * @return true if key exists
     */
    public boolean containsKey(String key) {
        synchronized (lock) {
            return gameData.containsKey(key);
        }
    }
    
    /**
     * Removes a key from the repository
     * @param key Data key
     * @return Removed value or null if not found
     */
    public Object remove(String key) {
        synchronized (lock) {
            Object value = gameData.remove(key);
            dataTimestamps.remove(key);
            return value;
        }
    }
    
    /**
     * Clears all data from the repository
     */
    public void clear() {
        synchronized (lock) {
            gameData.clear();
            dataTimestamps.clear();
            gameHistory.clear();
            statistics.reset();
        }
    }
    
    /**
     * Gets all data keys
     * @return Set of all keys
     */
    public Set<String> getAllKeys() {
        synchronized (lock) {
            return new HashSet<>(gameData.keySet());
        }
    }
    
    /**
     * Gets the timestamp for a data key
     * @param key Data key
     * @return Timestamp or 0 if not found
     */
    public long getTimestamp(String key) {
        synchronized (lock) {
            return dataTimestamps.getOrDefault(key, 0L);
        }
    }
    
    /**
     * Checks if data is stale (older than specified time)
     * @param key Data key
     * @param maxAge Maximum age in milliseconds
     * @return true if data is stale
     */
    public boolean isDataStale(String key, long maxAge) {
        long timestamp = getTimestamp(key);
        return (System.currentTimeMillis() - timestamp) > maxAge;
    }
    
    /**
     * Updates ball state
     * @param ballState Ball state object
     */
    public void updateBallState(T5Ball.BallState ballState) {
        put(KEY_BALL_STATE, ballState);
    }
    
    /**
     * Gets ball state
     * @return Ball state object
     */
    public T5Ball.BallState getBallState() {
        return get(KEY_BALL_STATE, T5Ball.BallState.class);
    }
    
    /**
     * Updates player scores
     * @param player1Score Player 1 score
     * @param player2Score Player 2 score
     */
    public void updateScores(int player1Score, int player2Score) {
        put(KEY_PLAYER1_SCORE, player1Score);
        put(KEY_PLAYER2_SCORE, player2Score);
        put(KEY_LAST_SCORE_TIME, System.currentTimeMillis());
        
        // Update statistics
        statistics.recordScore(player1Score, player2Score);
        
        // Log score event
        logGameEvent(GameEvent.EventType.SCORE, 
                    "Player 1: " + player1Score + ", Player 2: " + player2Score);
    }
    
    /**
     * Gets player scores
     * @return Array with [player1Score, player2Score]
     */
    public int[] getScores() {
        return new int[]{
            getInt(KEY_PLAYER1_SCORE, 0),
            getInt(KEY_PLAYER2_SCORE, 0)
        };
    }
    
    /**
     * Updates game running state
     * @param running Whether game is running
     */
    public void setGameRunning(boolean running) {
        put(KEY_GAME_RUNNING, running);
        
        if (running) {
            put(KEY_GAME_START_TIME, System.currentTimeMillis());
            logGameEvent(GameEvent.EventType.GAME_START, "Game started");
        } else {
            logGameEvent(GameEvent.EventType.GAME_STOP, "Game stopped");
        }
    }
    
    /**
     * Updates game paused state
     * @param paused Whether game is paused
     */
    public void setGamePaused(boolean paused) {
        put(KEY_GAME_PAUSED, paused);
        
        logGameEvent(paused ? GameEvent.EventType.GAME_PAUSE : GameEvent.EventType.GAME_RESUME,
                    paused ? "Game paused" : "Game resumed");
    }
    
    /**
     * Updates paddle position
     * @param player Player number (1 or 2)
     * @param y Y position
     */
    public void updatePaddlePosition(int player, double y) {
        String key = (player == 1) ? KEY_PLAYER1_PADDLE_Y : KEY_PLAYER2_PADDLE_Y;
        put(key, y);
    }
    
    /**
     * Gets paddle position
     * @param player Player number (1 or 2)
     * @return Y position
     */
    public double getPaddlePosition(int player) {
        String key = (player == 1) ? KEY_PLAYER1_PADDLE_Y : KEY_PLAYER2_PADDLE_Y;
        return getDouble(key, 300.0);
    }
    
    /**
     * Sets game winner
     * @param winner Winner player number (1 or 2)
     */
    public void setWinner(int winner) {
        put(KEY_WINNER, winner);
        logGameEvent(GameEvent.EventType.GAME_END, "Player " + winner + " wins!");
        
        // Update statistics
        statistics.recordGameEnd(winner);
    }
    
    /**
     * Gets game winner
     * @return Winner player number or null if no winner
     */
    public Integer getWinner() {
        return get(KEY_WINNER, Integer.class);
    }
    
    /**
     * Logs a data change
     * @param key Data key
     * @param value New value
     */
    private void logDataChange(String key, Object value) {
        // Could be extended to log to file or database
        System.out.println("Data changed: " + key + " = " + value);
    }
    
    /**
     * Logs a game event
     * @param type Event type
     * @param description Event description
     */
    public void logGameEvent(GameEvent.EventType type, String description) {
        GameEvent event = new GameEvent(type, description, System.currentTimeMillis());
        gameHistory.add(event);
        
        // Keep only last 100 events to prevent memory issues
        if (gameHistory.size() > 100) {
            gameHistory.remove(0);
        }
    }
    
    /**
     * Gets game history
     * @return List of game events
     */
    public List<GameEvent> getGameHistory() {
        return new ArrayList<>(gameHistory);
    }
    
    /**
     * Gets game statistics
     * @return Game statistics object
     */
    public GameStatistics getStatistics() {
        return statistics;
    }
    
    /**
     * Gets a snapshot of all current data
     * @return Map of all current data
     */
    public Map<String, Object> getDataSnapshot() {
        synchronized (lock) {
            return new HashMap<>(gameData);
        }
    }
    
    /**
     * Validates data consistency
     * @return true if data is consistent
     */
    public boolean validateDataConsistency() {
        synchronized (lock) {
            // Check if scores are non-negative
            int p1Score = getInt(KEY_PLAYER1_SCORE, 0);
            int p2Score = getInt(KEY_PLAYER2_SCORE, 0);
            
            if (p1Score < 0 || p2Score < 0) {
                return false;
            }
            
            // Check if paddle positions are within bounds
            double p1Y = getDouble(KEY_PLAYER1_PADDLE_Y, 300.0);
            double p2Y = getDouble(KEY_PLAYER2_PADDLE_Y, 300.0);
            
            if (p1Y < 0 || p1Y > 600 || p2Y < 0 || p2Y > 600) {
                return false;
            }
            
            // Check if game state is consistent
            boolean running = getBoolean(KEY_GAME_RUNNING, false);
            boolean paused = getBoolean(KEY_GAME_PAUSED, false);
            
            // Game cannot be paused if not running
            if (paused && !running) {
                return false;
            }
            
            return true;
        }
    }
    
    /**
     * Inner class for game events
     */
    public static class GameEvent {
        public enum EventType {
            GAME_START, GAME_STOP, GAME_PAUSE, GAME_RESUME, GAME_END,
            SCORE, PADDLE_MOVE, BALL_HIT, CHAT_MESSAGE
        }
        
        private EventType type;
        private String description;
        private long timestamp;
        
        public GameEvent(EventType type, String description, long timestamp) {
            this.type = type;
            this.description = description;
            this.timestamp = timestamp;
        }
        
        public EventType getType() { return type; }
        public String getDescription() { return description; }
        public long getTimestamp() { return timestamp; }
        
        @Override
        public String toString() {
            return String.format("[%d] %s: %s", timestamp, type, description);
        }
    }
    
    /**
     * Inner class for game statistics
     */
    public static class GameStatistics {
        private int totalGames;
        private int player1Wins;
        private int player2Wins;
        private int totalPlayer1Score;
        private int totalPlayer2Score;
        private long totalGameTime;
        private long lastGameStartTime;
        
        public GameStatistics() {
            reset();
        }
        
        public void reset() {
            totalGames = 0;
            player1Wins = 0;
            player2Wins = 0;
            totalPlayer1Score = 0;
            totalPlayer2Score = 0;
            totalGameTime = 0;
            lastGameStartTime = 0;
        }
        
        public void recordScore(int player1Score, int player2Score) {
            totalPlayer1Score += player1Score;
            totalPlayer2Score += player2Score;
        }
        
        public void recordGameStart() {
            lastGameStartTime = System.currentTimeMillis();
        }
        
        public void recordGameEnd(int winner) {
            totalGames++;
            if (winner == 1) {
                player1Wins++;
            } else if (winner == 2) {
                player2Wins++;
            }
            
            if (lastGameStartTime > 0) {
                totalGameTime += System.currentTimeMillis() - lastGameStartTime;
                lastGameStartTime = 0;
            }
        }
        
        public int getTotalGames() { return totalGames; }
        public int getPlayer1Wins() { return player1Wins; }
        public int getPlayer2Wins() { return player2Wins; }
        public int getTotalPlayer1Score() { return totalPlayer1Score; }
        public int getTotalPlayer2Score() { return totalPlayer2Score; }
        public long getTotalGameTime() { return totalGameTime; }
        
        public double getPlayer1WinRate() {
            return totalGames > 0 ? (double) player1Wins / totalGames : 0.0;
        }
        
        public double getPlayer2WinRate() {
            return totalGames > 0 ? (double) player2Wins / totalGames : 0.0;
        }
        
        public double getAverageGameTime() {
            return totalGames > 0 ? (double) totalGameTime / totalGames : 0.0;
        }
    }
}
