package assignment4;

/**
 * T5Subscriber - MQTT message subscriber class (Mock Implementation)
 * 
 * Responsibilities:
 * - Subscribes to MQTT topics for game communication
 * - Handles incoming messages and routes them to appropriate handlers
 * - Manages MQTT connection and reconnection
 * - Provides callback mechanism for message processing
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
public class T5Subscriber {
    
    // MQTT connection properties
    private String broker;
    private String clientId;
    private int qos;
    private boolean connected;
    
    // Game reference for message handling
    private T5Game game;
    
    // Connection settings
    private static final String DEFAULT_BROKER = "tcp://localhost:1883";
    private static final int DEFAULT_QOS = 1;
    private static final int KEEP_ALIVE_INTERVAL = 60;
    private static final int CONNECTION_TIMEOUT = 30;
    
    /**
     * Constructor for T5Subscriber
     * @param game Reference to the game instance
     */
    public T5Subscriber(T5Game game) {
        this.game = game;
        this.broker = DEFAULT_BROKER;
        this.clientId = "PongSubscriber_" + System.currentTimeMillis();
        this.qos = DEFAULT_QOS;
        this.connected = false;
        
        // Simulate connection
        connect();
    }
    
    /**
     * Constructor with custom broker
     * @param game Reference to the game instance
     * @param broker MQTT broker URL
     */
    public T5Subscriber(T5Game game, String broker) {
        this.game = game;
        this.broker = broker;
        this.clientId = "PongSubscriber_" + System.currentTimeMillis();
        this.qos = DEFAULT_QOS;
        this.connected = false;
        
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
     * Subscribes to a topic (Mock implementation)
     * @param topic MQTT topic to subscribe to
     */
    public void subscribe(String topic) {
        subscribe(topic, qos);
    }
    
    /**
     * Subscribes to a topic with specific QoS (Mock implementation)
     * @param topic MQTT topic to subscribe to
     * @param qos Quality of Service level
     */
    public void subscribe(String topic, int qos) {
        if (!connected) {
            System.err.println("Cannot subscribe: Not connected to MQTT broker");
            return;
        }
        
        System.out.println("Subscribed to topic: " + topic + " (QoS: " + qos + ") [Mock]");
    }
    
    /**
     * Unsubscribes from a topic (Mock implementation)
     * @param topic MQTT topic to unsubscribe from
     */
    public void unsubscribe(String topic) {
        if (!connected) return;
        
        System.out.println("Unsubscribed from topic: " + topic + " [Mock]");
    }
    
    /**
     * Simulates receiving a message (Mock implementation)
     * @param topic MQTT topic
     * @param message Message content
     */
    public void simulateMessageReceived(String topic, String message) {
        try {
            System.out.println("Received message on topic " + topic + ": " + message + " [Mock]");
            
            // Route message to game handler
            if (game != null) {
                game.handleMQTTMessage(topic, message);
            }
            
        } catch (Exception e) {
            System.err.println("Error processing MQTT message: " + e.getMessage());
            e.printStackTrace();
        }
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
        
        return String.format("Connected to %s (Client ID: %s, QoS: %d) [Mock]", 
                           broker, clientId, qos);
    }
}