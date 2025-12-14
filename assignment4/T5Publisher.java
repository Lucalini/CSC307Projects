package assignment4;

/**
 * T5Publisher - MQTT message publisher class (Mock Implementation)
 * 
 * Responsibilities:
 * - Publishes messages to MQTT topics for game communication
 * - Manages MQTT connection and message delivery
 * - Handles message serialization and formatting
 * - Provides reliable message publishing with retry logic
 * 
 * Note: This is a mock implementation that simulates MQTT functionality
 * without requiring actual MQTT dependencies. In a real implementation,
 * uncomment the MQTT imports and implement the actual MQTT client.
 * 
 * Table: 5
 * Author: Luca Verweyen
 * 
 * @author @Lucalini
 * @version 1.0
 */
public class T5Publisher {
    
    // MQTT connection properties
    private String broker;
    private String clientId;
    private int qos;
    private boolean connected;
    private boolean retained;
    
    // Message publishing settings
    private int maxRetryAttempts;
    private long retryDelay;
    
    // Connection settings
    private static final String DEFAULT_BROKER = "tcp://localhost:1883";
    private static final int DEFAULT_QOS = 1;
    private static final int KEEP_ALIVE_INTERVAL = 60;
    private static final int CONNECTION_TIMEOUT = 30;
    private static final int DEFAULT_MAX_RETRIES = 3;
    private static final long DEFAULT_RETRY_DELAY = 1000; // 1 second
    
    /**
     * Constructor for T5Publisher
     */
    public T5Publisher() {
        this.broker = DEFAULT_BROKER;
        this.clientId = "PongPublisher_" + System.currentTimeMillis();
        this.qos = DEFAULT_QOS;
        this.connected = false;
        this.retained = false;
        this.maxRetryAttempts = DEFAULT_MAX_RETRIES;
        this.retryDelay = DEFAULT_RETRY_DELAY;
        
        // Simulate connection
        connect();
    }
    
    /**
     * Constructor with custom broker
     * @param broker MQTT broker URL
     */
    public T5Publisher(String broker) {
        this.broker = broker;
        this.clientId = "PongPublisher_" + System.currentTimeMillis();
        this.qos = DEFAULT_QOS;
        this.connected = false;
        this.retained = false;
        this.maxRetryAttempts = DEFAULT_MAX_RETRIES;
        this.retryDelay = DEFAULT_RETRY_DELAY;
        
        // Simulate connection
        connect();
    }
    
    /**
     * Connects to MQTT broker (Mock implementation)
     */
    public void connect() {
        if (connected) return;
        
        try {
            System.out.println("Connecting to MQTT broker: " + broker);
            // Simulate connection delay
            Thread.sleep(100);
            connected = true;
            System.out.println("Connected to MQTT broker (Mock)");
            
        } catch (InterruptedException e) {
            System.err.println("Failed to connect to MQTT broker: " + e.getMessage());
            connected = false;
        }
    }
    
    /**
     * Disconnects from MQTT broker (Mock implementation)
     */
    public void disconnect() {
        if (!connected) return;
        
        try {
            connected = false;
            System.out.println("Disconnected from MQTT broker (Mock)");
        } catch (Exception e) {
            System.err.println("Failed to disconnect from MQTT broker: " + e.getMessage());
        }
    }
    
    /**
     * Publishes a message to a topic (Mock implementation)
     * @param topic MQTT topic
     * @param message Message content
     */
    public void publish(String topic, String message) {
        publish(topic, message, qos, retained);
    }
    
    /**
     * Publishes a message to a topic with specific QoS (Mock implementation)
     * @param topic MQTT topic
     * @param message Message content
     * @param qos Quality of Service level
     */
    public void publish(String topic, String message, int qos) {
        publish(topic, message, qos, retained);
    }
    
    /**
     * Publishes a message to a topic with specific QoS and retention (Mock implementation)
     * @param topic MQTT topic
     * @param message Message content
     * @param qos Quality of Service level
     * @param retained Whether message should be retained
     */
    public void publish(String topic, String message, int qos, boolean retained) {
        if (!connected) {
            System.err.println("Cannot publish: Not connected to MQTT broker");
            return;
        }
        
        System.out.println("Published message to topic " + topic + ": " + message + " [Mock]");
    }
    
    /**
     * Publishes a serializable object to a topic (Mock implementation)
     * @param topic MQTT topic
     * @param object Serializable object
     */
    public void publishObject(String topic, java.io.Serializable object) {
        try {
            // Serialize object to JSON or use Java serialization
            String message = serializeObject(object);
            publish(topic, message);
        } catch (Exception e) {
            System.err.println("Failed to serialize and publish object: " + e.getMessage());
        }
    }
    
    /**
     * Serializes an object to a string
     * @param object Object to serialize
     * @return Serialized string
     */
    private String serializeObject(java.io.Serializable object) {
        // Simple JSON-like serialization for basic objects
        if (object instanceof T5Ball.BallState) {
            T5Ball.BallState ballState = (T5Ball.BallState) object;
            return String.format("{\"x\":%.2f,\"y\":%.2f,\"vx\":%.2f,\"vy\":%.2f,\"color\":%d,\"visible\":%s}",
                               ballState.x, ballState.y, ballState.velocityX, ballState.velocityY,
                               ballState.colorRGB, ballState.isVisible);
        } else if (object instanceof T5Game.GameState) {
            T5Game.GameState gameState = (T5Game.GameState) object;
            return String.format("{\"p1Score\":%d,\"p2Score\":%d,\"running\":%s,\"paused\":%s,\"p1Y\":%.2f,\"p2Y\":%.2f}",
                               gameState.player1Score, gameState.player2Score, gameState.gameRunning,
                               gameState.gamePaused, gameState.player1PaddleY, gameState.player2PaddleY);
        } else {
            // Fallback to toString()
            return object.toString();
        }
    }
    
    /**
     * Publishes a chat message (Mock implementation)
     * @param message Chat message
     */
    public void publishChatMessage(String message) {
        publish("pong/chat/message", message);
    }
    
    /**
     * Publishes ball state (Mock implementation)
     * @param ballState Ball state object
     */
    public void publishBallState(T5Ball.BallState ballState) {
        publishObject("pong/ball/state", ballState);
    }
    
    /**
     * Publishes paddle movement (Mock implementation)
     * @param player Player number (1 or 2)
     * @param y Y position
     */
    public void publishPaddleMovement(int player, double y) {
        String message = player + ":" + y;
        publish("pong/paddle/movement", message);
    }
    
    /**
     * Publishes score update (Mock implementation)
     * @param player1Score Player 1 score
     * @param player2Score Player 2 score
     */
    public void publishScoreUpdate(int player1Score, int player2Score) {
        String message = player1Score + ":" + player2Score;
        publish("pong/score/update", message);
    }
    
    /**
     * Publishes game state (Mock implementation)
     * @param state Game state string
     */
    public void publishGameState(String state) {
        publish("pong/game/state", state);
    }
    
    /**
     * Checks if connected to MQTT broker
     * @return true if connected
     */
    public boolean isConnected() {
        return connected;
    }
    
    /**
     * Gets the client ID
     * @return Client ID
     */
    public String getClientId() {
        return clientId;
    }
    
    /**
     * Gets the broker URL
     * @return Broker URL
     */
    public String getBroker() {
        return broker;
    }
    
    /**
     * Sets the QoS level
     * @param qos Quality of Service level (0, 1, or 2)
     */
    public void setQos(int qos) {
        if (qos >= 0 && qos <= 2) {
            this.qos = qos;
        }
    }
    
    /**
     * Gets the current QoS level
     * @return QoS level
     */
    public int getQos() {
        return qos;
    }
    
    /**
     * Sets the retained flag
     * @param retained Whether messages should be retained
     */
    public void setRetained(boolean retained) {
        this.retained = retained;
    }
    
    /**
     * Gets the retained flag
     * @return Whether messages are retained
     */
    public boolean isRetained() {
        return retained;
    }
    
    /**
     * Sets the maximum retry attempts
     * @param maxRetryAttempts Maximum number of retry attempts
     */
    public void setMaxRetryAttempts(int maxRetryAttempts) {
        this.maxRetryAttempts = maxRetryAttempts;
    }
    
    /**
     * Gets the maximum retry attempts
     * @return Maximum number of retry attempts
     */
    public int getMaxRetryAttempts() {
        return maxRetryAttempts;
    }
    
    /**
     * Sets the retry delay
     * @param retryDelay Delay between retry attempts in milliseconds
     */
    public void setRetryDelay(long retryDelay) {
        this.retryDelay = retryDelay;
    }
    
    /**
     * Gets the retry delay
     * @return Delay between retry attempts in milliseconds
     */
    public long getRetryDelay() {
        return retryDelay;
    }
    
    /**
     * Closes the MQTT client (Mock implementation)
     */
    public void close() {
        try {
            if (connected) {
                disconnect();
            }
            connected = false;
        } catch (Exception e) {
            System.err.println("Error closing MQTT client: " + e.getMessage());
        }
    }
    
    /**
     * Reconnects to the MQTT broker (Mock implementation)
     */
    public void reconnect() {
        try {
            if (connected) {
                disconnect();
            }
            connect();
        } catch (Exception e) {
            System.err.println("Failed to reconnect: " + e.getMessage());
        }
    }
    
    /**
     * Gets connection statistics
     * @return Connection statistics string
     */
    public String getConnectionStats() {
        if (!isConnected()) {
            return "Not connected";
        }
        
        return String.format("Connected to %s (Client ID: %s, QoS: %d, Retained: %s) [Mock]", 
                           broker, clientId, qos, retained);
    }
}