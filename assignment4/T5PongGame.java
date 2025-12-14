package assignment4;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * T5PongGame - Main application class for the MQTT-based Pong game
 * 
 * Responsibilities:
 * - Creates and manages the main game window
 * - Handles application-level events and user interface
 * - Manages game initialization and cleanup
 * - Provides menu system and game controls
 * - Coordinates between all game components
 * 
 * Table: 5
 * Author: Luca Verweyen
 * 
 * @author @Lucalini
 * @version 1.0
 */
public class T5PongGame extends JFrame implements ActionListener, KeyListener {
    
    // Game components
    private T5Game game;
    private JPanel gamePanel;
    private JMenuBar menuBar;
    private JTextField chatInput;
    private JButton sendButton;
    private JLabel statusLabel;
    private JLabel scoreLabel;
    
    // Game settings
    private int playerNumber;
    private String playerName;
    
    // UI Constants
    private static final int WINDOW_WIDTH = 900;
    private static final int WINDOW_HEIGHT = 700;
    private static final String TITLE = "T5 Enhanced Pong Game - MQTT Multiplayer";
    
    /**
     * Constructor for T5PongGame
     * @param playerNumber Player number (1 or 2)
     */
    public T5PongGame(int playerNumber) {
        this.playerNumber = playerNumber;
        this.playerName = "Player " + playerNumber;
        
        initializeUI();
        setupMenuBar();
        setupGamePanel();
        setupChatPanel();
        setupStatusPanel();
        
        // Set up window properties
        setTitle(TITLE + " - " + playerName);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
        
        // Add key listener
        addKeyListener(this);
        setFocusable(true);
        
        // Pack and show
        pack();
        setVisible(true);
    }
    
    /**
     * Initializes the user interface
     */
    private void initializeUI() {
        setLayout(new BorderLayout());
        
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set look and feel: " + e.getMessage());
        }
    }
    
    /**
     * Sets up the menu bar
     */
    private void setupMenuBar() {
        menuBar = new JMenuBar();
        
        // Game menu
        JMenu gameMenu = new JMenu("Game");
        JMenuItem newGameItem = new JMenuItem("New Game");
        JMenuItem pauseItem = new JMenuItem("Pause/Resume");
        JMenuItem resetItem = new JMenuItem("Reset Game");
        JMenuItem exitItem = new JMenuItem("Exit");
        
        newGameItem.addActionListener(this);
        pauseItem.addActionListener(this);
        resetItem.addActionListener(this);
        exitItem.addActionListener(this);
        
        newGameItem.setActionCommand("NEW_GAME");
        pauseItem.setActionCommand("PAUSE");
        resetItem.setActionCommand("RESET");
        exitItem.setActionCommand("EXIT");
        
        gameMenu.add(newGameItem);
        gameMenu.add(pauseItem);
        gameMenu.add(resetItem);
        gameMenu.addSeparator();
        gameMenu.add(exitItem);
        
        // Settings menu
        JMenu settingsMenu = new JMenu("Settings");
        JMenuItem playerNameItem = new JMenuItem("Change Player Name");
        JMenuItem mqttSettingsItem = new JMenuItem("MQTT Settings");
        
        playerNameItem.addActionListener(this);
        mqttSettingsItem.addActionListener(this);
        
        playerNameItem.setActionCommand("PLAYER_NAME");
        mqttSettingsItem.setActionCommand("MQTT_SETTINGS");
        
        settingsMenu.add(playerNameItem);
        settingsMenu.add(mqttSettingsItem);
        
        // Help menu
        JMenu helpMenu = new JMenu("Help");
        JMenuItem controlsItem = new JMenuItem("Controls");
        JMenuItem aboutItem = new JMenuItem("About");
        
        controlsItem.addActionListener(this);
        aboutItem.addActionListener(this);
        
        controlsItem.setActionCommand("CONTROLS");
        aboutItem.setActionCommand("ABOUT");
        
        helpMenu.add(controlsItem);
        helpMenu.add(aboutItem);
        
        // Add menus to menu bar
        menuBar.add(gameMenu);
        menuBar.add(settingsMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    /**
     * Sets up the game panel
     */
    private void setupGamePanel() {
        game = new T5Game(playerNumber);
        gamePanel = new JPanel(new BorderLayout());
        gamePanel.add(game, BorderLayout.CENTER);
        add(gamePanel, BorderLayout.CENTER);
    }
    
    /**
     * Sets up the chat panel
     */
    private void setupChatPanel() {
        JPanel chatPanel = new JPanel(new BorderLayout());
        chatPanel.setBorder(BorderFactory.createTitledBorder("Chat"));
        chatPanel.setPreferredSize(new Dimension(WINDOW_WIDTH, 100));
        
        // Chat input
        JPanel inputPanel = new JPanel(new BorderLayout());
        chatInput = new JTextField();
        chatInput.setToolTipText("Type your message here...");
        chatInput.addActionListener(this);
        
        sendButton = new JButton("Send");
        sendButton.addActionListener(this);
        sendButton.setActionCommand("SEND_CHAT");
        
        inputPanel.add(chatInput, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        
        chatPanel.add(inputPanel, BorderLayout.SOUTH);
        
        add(chatPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Sets up the status panel
     */
    private void setupStatusPanel() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createLoweredBevelBorder());
        statusPanel.setPreferredSize(new Dimension(WINDOW_WIDTH, 30));
        
        statusLabel = new JLabel("Ready to play - Press Space to start or New Game from menu");
        scoreLabel = new JLabel("Score: 0 - 0");
        
        statusPanel.add(statusLabel, BorderLayout.WEST);
        statusPanel.add(scoreLabel, BorderLayout.EAST);
        
        add(statusPanel, BorderLayout.NORTH);
    }
    
    /**
     * Updates the status display
     */
    private void updateStatus() {
        if (game != null) {
            T5Game.GameState gameState = game.getGameState();
            
            String status;
            if (!gameState.gameRunning) {
                status = "Game stopped - Press Space to start or New Game from menu";
            } else if (gameState.gamePaused) {
                status = "Game paused - Press Space to resume";
            } else {
                status = "Game running - Use W/S or Arrow keys to move paddle";
            }
            
            statusLabel.setText(status);
            scoreLabel.setText(String.format("Score: %d - %d", 
                                           gameState.player1Score, gameState.player2Score));
        }
    }
    
    /**
     * Handles action events
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();
        
        switch (command) {
            case "NEW_GAME":
                startNewGame();
                break;
            case "PAUSE":
                pauseGame();
                break;
            case "RESET":
                resetGame();
                break;
            case "EXIT":
                exitGame();
                break;
            case "PLAYER_NAME":
                changePlayerName();
                break;
            case "MQTT_SETTINGS":
                showMQTTSettings();
                break;
            case "CONTROLS":
                showControls();
                break;
            case "ABOUT":
                showAbout();
                break;
            case "SEND_CHAT":
                sendChatMessage();
                break;
        }
    }
    
    /**
     * Starts a new game
     */
    private void startNewGame() {
        if (game != null) {
            game.startGame();
            updateStatus();
        }
    }
    
    /**
     * Pauses the game
     */
    private void pauseGame() {
        if (game != null) {
            game.pauseGame();
            updateStatus();
        }
    }
    
    /**
     * Resets the game
     */
    private void resetGame() {
        if (game != null) {
            game.resetGame();
            updateStatus();
        }
    }
    
    /**
     * Exits the game
     */
    private void exitGame() {
        if (game != null) {
            game.stopGame();
        }
        System.exit(0);
    }
    
    /**
     * Changes player name
     */
    private void changePlayerName() {
        String newName = JOptionPane.showInputDialog(this, 
            "Enter new player name:", playerName);
        if (newName != null && !newName.trim().isEmpty()) {
            playerName = newName.trim();
            setTitle(TITLE + " - " + playerName);
        }
    }
    
    /**
     * Shows MQTT settings dialog
     */
    private void showMQTTSettings() {
        JOptionPane.showMessageDialog(this, 
            "MQTT Settings:\n" +
            "Broker: localhost:1883\n" +
            "Topics: pong/ball/state, pong/paddle/movement, pong/score/update, pong/chat/message\n" +
            "QoS: 1\n" +
            "Auto-reconnect: Enabled",
            "MQTT Settings", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Shows controls dialog
     */
    private void showControls() {
        JOptionPane.showMessageDialog(this, 
            "Game Controls:\n\n" +
            "Player 1 (Left Paddle):\n" +
            "  W - Move up\n" +
            "  S - Move down\n" +
            "  Mouse - Move paddle\n\n" +
            "Player 2 (Right Paddle):\n" +
            "  ↑ - Move up\n" +
            "  ↓ - Move down\n" +
            "  Mouse - Move paddle\n\n" +
            "General:\n" +
            "  Space - Start/Pause game\n" +
            "  R - Reset game\n" +
            "  Esc - Stop game\n\n" +
            "Chat:\n" +
            "  Type message and press Enter or click Send",
            "Game Controls", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Shows about dialog
     */
    private void showAbout() {
        JOptionPane.showMessageDialog(this, 
            "T5 Enhanced Pong Game\n" +
            "MQTT Multiplayer Version\n\n" +
            "Table 5 Implementation\n" +
            "Features:\n" +
            "• Real-time multiplayer via MQTT\n" +
            "• Dynamic visual decorations\n" +
            "• Chat system\n" +
            "• Score-based effects\n" +
            "• Audience reactions\n\n" +
            "Built with Java Swing and Eclipse Paho MQTT Client",
            "About", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Sends a chat message
     */
    private void sendChatMessage() {
        String message = chatInput.getText().trim();
        if (!message.isEmpty() && game != null) {
            game.sendChatMessage(message);
            chatInput.setText("");
        }
    }
    
    /**
     * Handles key presses
     */
    @Override
    public void keyPressed(KeyEvent e) {
        if (game != null) {
            game.keyPressed(e);
            updateStatus();
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
        if (game != null) {
            game.keyReleased(e);
        }
    }
    
    @Override
    public void keyTyped(KeyEvent e) {
        if (game != null) {
            game.keyTyped(e);
        }
    }
    
    /**
     * Main method
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        // Parse command line arguments
        int playerNumber = 1;
        if (args.length > 0) {
            try {
                int parsedPlayerNumber = Integer.parseInt(args[0]);
                if (parsedPlayerNumber < 1 || parsedPlayerNumber > 2) {
                    System.err.println("Player number must be 1 or 2. Using default: 1");
                } else {
                    playerNumber = parsedPlayerNumber;
                }
            } catch (NumberFormatException e) {
                System.err.println("Invalid player number. Using default: 1");
            }
        }
        
        // Set system properties for better performance
        System.setProperty("sun.java2d.opengl", "true");
        System.setProperty("sun.java2d.d3d", "true");
        
        // Create and show the game
        final int finalPlayerNumber = playerNumber;
        SwingUtilities.invokeLater(() -> {
            try {
                new T5PongGame(finalPlayerNumber);
            } catch (Exception e) {
                System.err.println("Failed to start game: " + e.getMessage());
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, 
                    "Failed to start game: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
