package planitpoker.ui;

import planitpoker.service.PlayerService;
import planitpoker.service.GameRoomManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main application window for PlanIT Poker.
 * Manages the overall UI flow and navigation between panels.
 * 
 * @author Luca Verweyen (@Lucalini)
 */
public class MainFrame extends JFrame {
    
    private static final String TITLE = "PlanIT Poker - Distributed Planning Tool";
    private static final int DEFAULT_WIDTH = 800;
    private static final int DEFAULT_HEIGHT = 600;
    
    private CardLayout cardLayout;
    private JPanel mainPanel;
    
    // UI Panels
    private LoginPanel loginPanel;
    private LobbyPanel lobbyPanel;
    private GamePanel gamePanel;
    
    // Services
    private PlayerService playerService;
    private GameRoomManager roomManager;
    
    /**
     * Constructor for MainFrame
     */
    public MainFrame() {
        initializeServices();
        initializeUI();
        setupEventHandlers();
    }
    
    /**
     * Initialize the services
     */
    private void initializeServices() {
        try {
            roomManager = GameRoomManager.getInstance();
            roomManager.initialize();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Failed to initialize room manager: " + e.getMessage(),
                "Initialization Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
    
    /**
     * Initialize the user interface
     */
    private void initializeUI() {
        setTitle(TITLE);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(DEFAULT_WIDTH, DEFAULT_HEIGHT);
        setLocationRelativeTo(null);
        
        // Set up the card layout for panel switching
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        // Create panels
        loginPanel = new LoginPanel(this);
        lobbyPanel = new LobbyPanel(this);
        gamePanel = new GamePanel(this);
        
        // Add panels to card layout
        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(lobbyPanel, "LOBBY");
        mainPanel.add(gamePanel, "GAME");
        
        add(mainPanel);
        
        // Start with login panel
        showLoginPanel();
        
        // Set up menu bar
        setupMenuBar();
    }
    
    /**
     * Set up the menu bar
     */
    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // File menu
        JMenu fileMenu = new JMenu("File");
        
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> exitApplication());
        fileMenu.add(exitItem);
        
        // Help menu
        JMenu helpMenu = new JMenu("Help");
        
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    /**
     * Set up event handlers
     */
    private void setupEventHandlers() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });
    }
    
    /**
     * Show the login panel
     */
    public void showLoginPanel() {
        cardLayout.show(mainPanel, "LOGIN");
        setTitle(TITLE + " - Login");
    }
    
    /**
     * Show the lobby panel
     */
    public void showLobbyPanel() {
        cardLayout.show(mainPanel, "LOBBY");
        setTitle(TITLE + " - Lobby");
        lobbyPanel.refreshRoomList();
    }
    
    /**
     * Show the game panel
     */
    public void showGamePanel() {
        cardLayout.show(mainPanel, "GAME");
        if (playerService != null && playerService.getCurrentRoomId() != null) {
            setTitle(TITLE + " - Room: " + playerService.getCurrentRoomId());
        } else {
            setTitle(TITLE + " - Game");
        }
        gamePanel.refreshGameState();
    }
    
    /**
     * Handle successful login
     * @param playerId The player ID
     * @param playerName The player name
     */
    public void onLoginSuccess(String playerId, String playerName) {
        try {
            playerService = new PlayerService(playerId, playerName);
            playerService.connect();
            
            // Set up service listeners
            setupServiceListeners();
            
            lobbyPanel.setPlayerService(playerService);
            gamePanel.setPlayerService(playerService);
            
            showLobbyPanel();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Failed to connect to service: " + e.getMessage(),
                "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Set up service listeners for UI updates
     */
    private void setupServiceListeners() {
        if (playerService == null) {
            return;
        }
        
        playerService.addListener("mainFrame", (eventType, data) -> {
            SwingUtilities.invokeLater(() -> {
                switch (eventType) {
                    case "roomJoined":
                        showGamePanel();
                        break;
                    case "roomLeft":
                        showLobbyPanel();
                        break;
                    case "error":
                        String errorMessage = (String) data.get("message");
                        JOptionPane.showMessageDialog(this, errorMessage, "Error", JOptionPane.ERROR_MESSAGE);
                        break;
                }
            });
        });
    }
    
    /**
     * Get the player service
     * @return PlayerService instance or null
     */
    public PlayerService getPlayerService() {
        return playerService;
    }
    
    /**
     * Get the room manager
     * @return GameRoomManager instance
     */
    public GameRoomManager getRoomManager() {
        return roomManager;
    }
    
    /**
     * Show about dialog
     */
    private void showAboutDialog() {
        String message = "PlanIT Poker - Distributed Planning Tool\n\n" +
                "A distributed implementation of Planning Poker for agile teams.\n" +
                "Uses MQTT for real-time communication and implements various\n" +
                "design patterns including Observer, Factory, and Singleton.\n\n" +
                "Author: Luca Verweyen (@Lucalini)\n" +
                "Assignment 5 - CSC 307";
        
        JOptionPane.showMessageDialog(this, message, "About PlanIT Poker", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Exit the application gracefully
     */
    private void exitApplication() {
        int option = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to exit PlanIT Poker?",
            "Confirm Exit", JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            // Cleanup services
            if (playerService != null) {
                playerService.disconnect();
            }
            if (roomManager != null) {
                roomManager.shutdown();
            }
            
            System.exit(0);
        }
    }
    
    /**
     * Main method to start the application
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        // Set system look and feel
        try {
            // Set to Metal Look and Feel (cross-platform default)
            UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel");
        } catch (Exception e) {
            // Use default look and feel if system L&F fails
            System.err.println("Could not set system look and feel: " + e.getMessage());
        }
        
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
