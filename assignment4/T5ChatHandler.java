package assignment4;

import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * T5ChatHandler - Player messaging system class
 * 
 * Responsibilities:
 * - Manages chat messages between players
 * - Displays chat messages on the game screen
 * - Handles message formatting and display limits
 * - Provides chat input and output functionality
 * - Manages message history and cleanup
 * 
 * Table: 5
 * Author: Luca Verweyen
 * 
 * @author @Lucalini
 * @version 1.0
 */
public class T5ChatHandler {
    
    // Chat message storage
    private List<ChatMessage> messages;
    private int maxMessages;
    private long messageDisplayTime;
    
    // Display properties
    private Font chatFont;
    private Color chatBackgroundColor;
    private Color chatTextColor;
    private Color player1Color;
    private Color player2Color;
    private int chatX, chatY;
    private int chatWidth, chatHeight;
    private int maxDisplayMessages;
    
    // Message filtering
    private boolean profanityFilter;
    private Set<String> blockedWords;
    
    // Constants
    private static final int DEFAULT_MAX_MESSAGES = 50;
    private static final long DEFAULT_DISPLAY_TIME = 5000; // 5 seconds
    private static final int DEFAULT_MAX_DISPLAY = 8;
    private static final int CHAT_WIDTH = 300;
    private static final int CHAT_HEIGHT = 150;
    
    /**
     * Constructor for T5ChatHandler
     */
    public T5ChatHandler() {
        this.messages = new ArrayList<>();
        this.maxMessages = DEFAULT_MAX_MESSAGES;
        this.messageDisplayTime = DEFAULT_DISPLAY_TIME;
        this.maxDisplayMessages = DEFAULT_MAX_DISPLAY;
        
        // Initialize display properties
        this.chatFont = new Font("Arial", Font.PLAIN, 12);
        this.chatBackgroundColor = new Color(0, 0, 0, 150);
        this.chatTextColor = Color.WHITE;
        this.player1Color = Color.BLUE;
        this.player2Color = Color.RED;
        this.chatX = 10;
        this.chatY = 10;
        this.chatWidth = CHAT_WIDTH;
        this.chatHeight = CHAT_HEIGHT;
        
        // Initialize profanity filter
        this.profanityFilter = true;
        this.blockedWords = new HashSet<>();
        initializeBlockedWords();
    }
    
    /**
     * Initializes blocked words for profanity filter
     */
    private void initializeBlockedWords() {
        // Add some basic blocked words (this would be more comprehensive in a real implementation)
        blockedWords.add("spam");
        blockedWords.add("hack");
        blockedWords.add("cheat");
        // Add more as needed
    }
    
    /**
     * Adds a chat message
     * @param message Message text
     * @param player Player number (1 or 2)
     */
    public void addMessage(String message, int player) {
        addMessage(message, player, System.currentTimeMillis());
    }
    
    /**
     * Adds a chat message with timestamp
     * @param message Message text
     * @param player Player number (1 or 2)
     * @param timestamp Message timestamp
     */
    public void addMessage(String message, int player, long timestamp) {
        // Apply profanity filter
        if (profanityFilter) {
            message = filterMessage(message);
        }
        
        // Limit message length
        if (message.length() > 100) {
            message = message.substring(0, 100) + "...";
        }
        
        // Create chat message
        ChatMessage chatMessage = new ChatMessage(message, player, timestamp);
        messages.add(chatMessage);
        
        // Remove old messages if limit exceeded
        if (messages.size() > maxMessages) {
            messages.remove(0);
        }
        
        // Log to console for debugging
        System.out.println("Chat [" + player + "]: " + message);
    }
    
    /**
     * Adds a chat message (overloaded for external use)
     * @param fullMessage Full message string (e.g., "Player 1: Hello")
     */
    public void addMessage(String fullMessage) {
        // Parse player number and message
        int player = 1; // Default
        String message = fullMessage;
        
        if (fullMessage.startsWith("Player 1:")) {
            player = 1;
            message = fullMessage.substring(9).trim();
        } else if (fullMessage.startsWith("Player 2:")) {
            player = 2;
            message = fullMessage.substring(9).trim();
        }
        
        addMessage(message, player);
    }
    
    /**
     * Filters message for profanity
     * @param message Original message
     * @return Filtered message
     */
    private String filterMessage(String message) {
        String filtered = message.toLowerCase();
        
        for (String blockedWord : blockedWords) {
            if (filtered.contains(blockedWord.toLowerCase())) {
                // Replace with asterisks
                String replacement = "*".repeat(blockedWord.length());
                message = message.replaceAll("(?i)" + blockedWord, replacement);
            }
        }
        
        return message;
    }
    
    /**
     * Renders chat messages on the graphics context
     * @param g Graphics2D context
     */
    public void render(Graphics2D g) {
        if (messages.isEmpty()) return;
        
        // Enable anti-aliasing
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw chat background
        g.setColor(chatBackgroundColor);
        g.fillRoundRect(chatX, chatY, chatWidth, chatHeight, 10, 10);
        
        // Draw chat border
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(1));
        g.drawRoundRect(chatX, chatY, chatWidth, chatHeight, 10, 10);
        
        // Set font
        g.setFont(chatFont);
        FontMetrics fm = g.getFontMetrics();
        int lineHeight = fm.getHeight() + 2;
        
        // Get recent messages to display
        List<ChatMessage> displayMessages = getRecentMessages();
        
        // Draw messages
        int yOffset = chatY + 15;
        for (int i = 0; i < displayMessages.size() && yOffset < chatY + chatHeight - 10; i++) {
            ChatMessage msg = displayMessages.get(i);
            
            // Set color based on player
            if (msg.getPlayer() == 1) {
                g.setColor(player1Color);
            } else {
                g.setColor(player2Color);
            }
            
            // Draw player indicator
            String playerText = "P" + msg.getPlayer() + ": ";
            g.drawString(playerText, chatX + 5, yOffset);
            
            // Draw message text
            g.setColor(chatTextColor);
            String messageText = msg.getMessage();
            
            // Wrap long messages
            List<String> wrappedLines = wrapText(messageText, chatWidth - 50);
            for (String line : wrappedLines) {
                g.drawString(line, chatX + 30, yOffset);
                yOffset += lineHeight;
                
                if (yOffset >= chatY + chatHeight - 10) break;
            }
        }
    }
    
    /**
     * Gets recent messages for display
     * @return List of recent messages
     */
    private List<ChatMessage> getRecentMessages() {
        long currentTime = System.currentTimeMillis();
        List<ChatMessage> recentMessages = new ArrayList<>();
        
        // Get messages from the end of the list (most recent)
        for (int i = messages.size() - 1; i >= 0 && recentMessages.size() < maxDisplayMessages; i--) {
            ChatMessage msg = messages.get(i);
            
            // Check if message is still within display time
            if (currentTime - msg.getTimestamp() <= messageDisplayTime) {
                recentMessages.add(0, msg); // Add to beginning to maintain order
            }
        }
        
        return recentMessages;
    }
    
    /**
     * Wraps text to fit within specified width
     * @param text Text to wrap
     * @param maxWidth Maximum width in pixels
     * @return List of wrapped lines
     */
    private List<String> wrapText(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        FontMetrics fm = new FontMetrics(chatFont) {};
        
        String[] words = text.split(" ");
        StringBuilder currentLine = new StringBuilder();
        
        for (String word : words) {
            String testLine = currentLine.length() > 0 ? currentLine + " " + word : word;
            int width = fm.stringWidth(testLine);
            
            if (width <= maxWidth) {
                currentLine = new StringBuilder(testLine);
            } else {
                if (currentLine.length() > 0) {
                    lines.add(currentLine.toString());
                    currentLine = new StringBuilder(word);
                } else {
                    // Single word is too long, add it anyway
                    lines.add(word);
                }
            }
        }
        
        if (currentLine.length() > 0) {
            lines.add(currentLine.toString());
        }
        
        return lines;
    }
    
    /**
     * Clears all messages
     */
    public void clearMessages() {
        messages.clear();
    }
    
    /**
     * Removes old messages
     */
    public void cleanupOldMessages() {
        long currentTime = System.currentTimeMillis();
        messages.removeIf(msg -> currentTime - msg.getTimestamp() > messageDisplayTime * 2);
    }
    
    /**
     * Sets chat position
     * @param x X coordinate
     * @param y Y coordinate
     */
    public void setPosition(int x, int y) {
        this.chatX = x;
        this.chatY = y;
    }
    
    /**
     * Sets chat size
     * @param width Width in pixels
     * @param height Height in pixels
     */
    public void setSize(int width, int height) {
        this.chatWidth = width;
        this.chatHeight = height;
    }
    
    /**
     * Sets chat font
     * @param font Font to use
     */
    public void setFont(Font font) {
        this.chatFont = font;
    }
    
    /**
     * Sets player colors
     * @param player1Color Player 1 color
     * @param player2Color Player 2 color
     */
    public void setPlayerColors(Color player1Color, Color player2Color) {
        this.player1Color = player1Color;
        this.player2Color = player2Color;
    }
    
    /**
     * Sets message display time
     * @param displayTime Display time in milliseconds
     */
    public void setMessageDisplayTime(long displayTime) {
        this.messageDisplayTime = displayTime;
    }
    
    /**
     * Sets maximum number of messages to display
     * @param maxDisplay Maximum number of messages
     */
    public void setMaxDisplayMessages(int maxDisplay) {
        this.maxDisplayMessages = maxDisplay;
    }
    
    /**
     * Enables or disables profanity filter
     * @param enabled Whether profanity filter is enabled
     */
    public void setProfanityFilter(boolean enabled) {
        this.profanityFilter = enabled;
    }
    
    /**
     * Adds a blocked word
     * @param word Word to block
     */
    public void addBlockedWord(String word) {
        blockedWords.add(word.toLowerCase());
    }
    
    /**
     * Removes a blocked word
     * @param word Word to unblock
     */
    public void removeBlockedWord(String word) {
        blockedWords.remove(word.toLowerCase());
    }
    
    /**
     * Gets all messages
     * @return List of all messages
     */
    public List<ChatMessage> getAllMessages() {
        return new ArrayList<>(messages);
    }
    
    /**
     * Gets messages from a specific player
     * @param player Player number
     * @return List of messages from player
     */
    public List<ChatMessage> getMessagesFromPlayer(int player) {
        List<ChatMessage> playerMessages = new ArrayList<>();
        for (ChatMessage msg : messages) {
            if (msg.getPlayer() == player) {
                playerMessages.add(msg);
            }
        }
        return playerMessages;
    }
    
    /**
     * Gets message count
     * @return Number of messages
     */
    public int getMessageCount() {
        return messages.size();
    }
    
    /**
     * Inner class for chat messages
     */
    public static class ChatMessage {
        private String message;
        private int player;
        private long timestamp;
        
        public ChatMessage(String message, int player, long timestamp) {
            this.message = message;
            this.player = player;
            this.timestamp = timestamp;
        }
        
        public String getMessage() { return message; }
        public int getPlayer() { return player; }
        public long getTimestamp() { return timestamp; }
        
        @Override
        public String toString() {
            return String.format("[%d] Player %d: %s", timestamp, player, message);
        }
    }
}
