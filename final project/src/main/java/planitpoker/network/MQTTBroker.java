package planitpoker.network;

import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import planitpoker.messaging.Message;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * MQTT Broker service for distributed PlanIT Poker communication.
 * Implements Singleton pattern for single broker instance.
 * 
 * @author Luca Verweyen (@Lucalini)
 */
public class MQTTBroker {
    
    /**
     * Broker URL can be overridden via:
     * - System property: -Dplanitpoker.brokerUrl=tcp://host:1883
     * - Environment variable: PLANITPOKER_BROKER_URL
     */
    private static final String BROKER_URL = resolveBrokerUrl();
    private static final String CLIENT_ID_PREFIX = "PlanitPoker_";
    private static final String ROOM_TOPIC_PREFIX = "planitpoker/room/";
    private static final String GLOBAL_TOPIC = "planitpoker/global";
    
    // Singleton instance
    private static volatile MQTTBroker instance;
    private static final Object lock = new Object();
    
    private MqttClient client;
    private final ConcurrentHashMap<String, Set<MessageListener>> listeners;
    private final Set<String> subscribedTopics;
    private String clientId;
    
    /**
     * Private constructor for Singleton pattern
     */
    private MQTTBroker() {
        this.listeners = new ConcurrentHashMap<>();
        this.subscribedTopics = new CopyOnWriteArraySet<>();
        this.clientId = CLIENT_ID_PREFIX + System.currentTimeMillis();
    }
    
    /**
     * Get the singleton instance of MQTTBroker
     * @return MQTTBroker instance
     */
    public static MQTTBroker getInstance() {
        if (instance == null) {
            synchronized (lock) {
                if (instance == null) {
                    instance = new MQTTBroker();
                }
            }
        }
        return instance;
    }
    
    /**
     * Connect to the MQTT broker
     * @throws MqttException if connection fails
     */
    public void connect() throws MqttException {
        if (client != null && client.isConnected()) {
            return;
        }
        
        try {
            MemoryPersistence persistence = new MemoryPersistence();
            client = new MqttClient(BROKER_URL, clientId, persistence);
            
            MqttConnectOptions connectOptions = new MqttConnectOptions();
            connectOptions.setCleanSession(true);
            connectOptions.setConnectionTimeout(10);
            connectOptions.setKeepAliveInterval(20);
            connectOptions.setAutomaticReconnect(true);
            
            // Set up message callback
            client.setCallback(new MqttCallbackExtended() {
                @Override
                public void connectComplete(boolean reconnect, String serverURI) {
                    System.out.println("MQTT connection complete: " + (reconnect ? "reconnected" : "connected"));
                    resubscribeToTopics();
                }
                
                @Override
                public void connectionLost(Throwable cause) {
                    System.err.println("MQTT connection lost: " + cause.getMessage());
                }
                
                @Override
                public void messageArrived(String topic, MqttMessage message) throws Exception {
                    handleIncomingMessage(topic, message);
                }
                
                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {
                    // Message delivery confirmation
                }
            });
            
            client.connect(connectOptions);
            System.out.println("Connected to MQTT broker: " + BROKER_URL);
            
        } catch (MqttException e) {
            System.err.println("Failed to connect to MQTT broker: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Disconnect from the MQTT broker
     */
    public void disconnect() {
        if (client != null && client.isConnected()) {
            try {
                client.disconnect();
                client.close();
                System.out.println("Disconnected from MQTT broker");
            } catch (MqttException e) {
                System.err.println("Error disconnecting from MQTT broker: " + e.getMessage());
            }
        }
    }
    
    /**
     * Subscribe to a room topic
     * @param roomId The room identifier
     * @param listener The message listener
     */
    public void subscribeToRoom(String roomId, MessageListener listener) {
        String topic = ROOM_TOPIC_PREFIX + roomId;
        subscribeToTopic(topic, listener);
    }
    
    /**
     * Subscribe to global topic
     * @param listener The message listener
     */
    public void subscribeToGlobal(MessageListener listener) {
        subscribeToTopic(GLOBAL_TOPIC, listener);
    }
    
    /**
     * Subscribe to a specific topic
     * @param topic The topic to subscribe to
     * @param listener The message listener
     */
    private void subscribeToTopic(String topic, MessageListener listener) {
        listeners.computeIfAbsent(topic, k -> new CopyOnWriteArraySet<>()).add(listener);
        // Track desired subscriptions even if we're currently disconnected, so reconnect can resubscribe.
        subscribedTopics.add(topic);
        
        if (client != null && client.isConnected()) {
            try {
                client.subscribe(topic, 1);
                System.out.println("Subscribed to topic: " + topic);
            } catch (MqttException e) {
                System.err.println("Failed to subscribe to topic " + topic + ": " + e.getMessage());
            }
        }
    }
    
    /**
     * Unsubscribe from a room topic
     * @param roomId The room identifier
     * @param listener The message listener to remove
     */
    public void unsubscribeFromRoom(String roomId, MessageListener listener) {
        String topic = ROOM_TOPIC_PREFIX + roomId;
        unsubscribeFromTopic(topic, listener);
    }
    
    /**
     * Unsubscribe from a specific topic
     * @param topic The topic to unsubscribe from
     * @param listener The message listener to remove
     */
    private void unsubscribeFromTopic(String topic, MessageListener listener) {
        Set<MessageListener> topicListeners = listeners.get(topic);
        if (topicListeners != null) {
            topicListeners.remove(listener);
            if (topicListeners.isEmpty()) {
                listeners.remove(topic);
                subscribedTopics.remove(topic);
                
                if (client != null && client.isConnected()) {
                    try {
                        client.unsubscribe(topic);
                        System.out.println("Unsubscribed from topic: " + topic);
                    } catch (MqttException e) {
                        System.err.println("Failed to unsubscribe from topic " + topic + ": " + e.getMessage());
                    }
                }
            }
        }
    }
    
    /**
     * Publish a message to a room topic
     * @param roomId The room identifier
     * @param message The message to publish
     */
    public void publishToRoom(String roomId, Message message) {
        String topic = ROOM_TOPIC_PREFIX + roomId;
        publishMessage(topic, message);
    }
    
    /**
     * Publish a message to the global topic
     * @param message The message to publish
     */
    public void publishToGlobal(Message message) {
        publishMessage(GLOBAL_TOPIC, message);
    }
    
    /**
     * Publish a message to a specific topic
     * @param topic The topic to publish to
     * @param message The message to publish
     */
    private void publishMessage(String topic, Message message) {
        if (client == null || !client.isConnected()) {
            System.err.println("Cannot publish message: MQTT client not connected");
            return;
        }
        
        try {
            String jsonMessage = message.toJson();
            MqttMessage mqttMessage = new MqttMessage(jsonMessage.getBytes());
            mqttMessage.setQos(1);
            mqttMessage.setRetained(false);
            
            client.publish(topic, mqttMessage);
            System.out.println("Published message to topic " + topic + ": " + message.getType());
            
        } catch (MqttException e) {
            System.err.println("Failed to publish message to topic " + topic + ": " + e.getMessage());
        }
    }
    
    /**
     * Handle incoming MQTT messages
     * @param topic The topic the message was received on
     * @param mqttMessage The MQTT message
     */
    private void handleIncomingMessage(String topic, MqttMessage mqttMessage) {
        try {
            String jsonMessage = new String(mqttMessage.getPayload());
            Set<MessageListener> topicListeners = listeners.get(topic);
            
            if (topicListeners != null) {
                for (MessageListener listener : topicListeners) {
                    try {
                        listener.onMessage(topic, jsonMessage);
                    } catch (Exception e) {
                        System.err.println("Error in message listener: " + e.getMessage());
                    }
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error processing incoming message: " + e.getMessage());
        }
    }
    
    /**
     * Resubscribe to all topics after reconnection
     */
    private void resubscribeToTopics() {
        for (String topic : subscribedTopics) {
            try {
                client.subscribe(topic, 1);
                System.out.println("Resubscribed to topic: " + topic);
            } catch (MqttException e) {
                System.err.println("Failed to resubscribe to topic " + topic + ": " + e.getMessage());
            }
        }
    }
    
    /**
     * Check if the broker is connected
     * @return true if connected, false otherwise
     */
    public boolean isConnected() {
        return client != null && client.isConnected();
    }

    private static String resolveBrokerUrl() {
        String fromProp = System.getProperty("planitpoker.brokerUrl");
        if (fromProp != null && !fromProp.isBlank()) {
            return fromProp.trim();
        }
        String fromEnv = System.getenv("PLANITPOKER_BROKER_URL");
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv.trim();
        }
        return "tcp://localhost:1883";
    }
    
    /**
     * Interface for message listeners
     */
    public interface MessageListener {
        void onMessage(String topic, String message);
    }
}
