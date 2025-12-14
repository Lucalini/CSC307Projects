package planitpoker.ui;

import planitpoker.game.PokerGameEngine;
import planitpoker.model.Player;
import planitpoker.service.PlayerService;
import planitpoker.service.GameRoomManager;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Arrays;
import java.util.Map;

/**
 * Main game panel for Planning Poker sessions.
 * Handles voting, estimation, and game state display.
 * 
 * @author Luca Verweyen (@Lucalini)
 */
public class GamePanel extends JPanel {
    
    private final MainFrame mainFrame;
    
    // Services
    private PlayerService playerService;
    private GameRoomManager roomManager;
    
    // UI Components
    private JLabel roomInfoLabel;
    private JLabel currentStoryLabel;
    private JLabel gameStateLabel;
    private JTextArea playersArea;
    private JPanel estimateButtonsPanel;
    private JTextField storyField;
    private JButton startVotingButton;
    private JButton endVotingButton;
    private JButton revealCardsButton;
    private JButton leaveRoomButton;
    private JTextArea resultsArea;
    
    // Current state
    private String selectedEstimate;
    private final String[] estimateValues = {"0", "1", "2", "3", "5", "8", "13", "21", "34", "55", "89", "?", "∞"};
    
    /**
     * Constructor for GamePanel
     * @param mainFrame The main application frame
     */
    public GamePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.roomManager = mainFrame.getRoomManager();
        initializeUI();
    }
    
    /**
     * Set the player service
     * @param playerService The player service instance
     */
    public void setPlayerService(PlayerService playerService) {
        this.playerService = playerService;
        setupServiceListeners();
    }
    
    /**
     * Initialize the user interface
     */
    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        // Header panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        // Main content panel
        JPanel contentPanel = createContentPanel();
        add(contentPanel, BorderLayout.CENTER);
        
        // Control panel
        JPanel controlPanel = createControlPanel();
        add(controlPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Create the header panel
     * @return JPanel with header components
     */
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(63, 81, 181));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        roomInfoLabel = new JLabel("Room: Loading...");
        roomInfoLabel.setFont(new Font("Arial", Font.BOLD, 18));
        roomInfoLabel.setForeground(Color.WHITE);
        
        leaveRoomButton = new JButton("Leave Room");
        leaveRoomButton.setBackground(new Color(244, 67, 54));
        leaveRoomButton.setForeground(Color.WHITE);
        leaveRoomButton.setFocusPainted(false);
        leaveRoomButton.addActionListener(e -> leaveRoom());
        
        panel.add(roomInfoLabel, BorderLayout.WEST);
        panel.add(leaveRoomButton, BorderLayout.EAST);
        
        return panel;
    }
    
    /**
     * Create the main content panel
     * @return JPanel with content components
     */
    private JPanel createContentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Left panel - game info and players
        JPanel leftPanel = createLeftPanel();
        
        // Center panel - voting area
        JPanel centerPanel = createCenterPanel();
        
        // Right panel - results
        JPanel rightPanel = createRightPanel();
        
        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(rightPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    /**
     * Create the left panel with game info and players
     * @return JPanel with left panel components
     */
    private JPanel createLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(200, 400));
        
        // Game state panel
        JPanel statePanel = new JPanel(new GridLayout(3, 1, 5, 5));
        statePanel.setBorder(BorderFactory.createTitledBorder("Game State"));
        
        currentStoryLabel = new JLabel("No story selected");
        currentStoryLabel.setFont(new Font("Arial", Font.BOLD, 12));
        
        gameStateLabel = new JLabel("WAITING");
        gameStateLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        
        statePanel.add(new JLabel("Current Story:"));
        statePanel.add(currentStoryLabel);
        statePanel.add(gameStateLabel);
        
        // Players panel
        JPanel playersPanel = new JPanel(new BorderLayout());
        playersPanel.setBorder(BorderFactory.createTitledBorder("Players"));
        
        playersArea = new JTextArea(15, 20);
        playersArea.setEditable(false);
        playersArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane playersScroll = new JScrollPane(playersArea);
        
        playersPanel.add(playersScroll, BorderLayout.CENTER);
        
        panel.add(statePanel, BorderLayout.NORTH);
        panel.add(playersPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Create the center panel with voting area
     * @return JPanel with center panel components
     */
    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Voting Area"));
        
        // Story input panel
        JPanel storyPanel = new JPanel(new FlowLayout());
        storyPanel.add(new JLabel("Story:"));
        storyField = new JTextField(20);
        storyPanel.add(storyField);
        
        // Instructions panel
        JPanel instructionsPanel = new JPanel(new BorderLayout());
        JTextArea instructionsArea = new JTextArea(3, 30);
        instructionsArea.setText("Instructions:\n1. Moderator: Enter a story and click 'Start Voting'\n2. Players: Select your estimate when voting is active\n3. Moderator: Click 'Reveal Cards' to show results");
        instructionsArea.setEditable(false);
        instructionsArea.setFont(new Font("Arial", Font.PLAIN, 11));
        instructionsArea.setBackground(new Color(245, 245, 245));
        instructionsPanel.add(instructionsArea, BorderLayout.CENTER);
        
        // Estimate buttons panel
        estimateButtonsPanel = new JPanel(new GridLayout(3, 5, 5, 5));
        estimateButtonsPanel.setBorder(BorderFactory.createTitledBorder("Select Your Estimate"));
        
        createEstimateButtons();
        
        // Combine story and instructions panels
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(storyPanel, BorderLayout.NORTH);
        topPanel.add(instructionsPanel, BorderLayout.CENTER);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(estimateButtonsPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Create the right panel with results
     * @return JPanel with right panel components
     */
    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(200, 400));
        panel.setBorder(BorderFactory.createTitledBorder("Results"));
        
        resultsArea = new JTextArea(20, 20);
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane resultsScroll = new JScrollPane(resultsArea);
        
        panel.add(resultsScroll, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Create the control panel
     * @return JPanel with control components
     */
    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        startVotingButton = new JButton("Start Voting");
        startVotingButton.setBackground(new Color(76, 175, 80));
        startVotingButton.setForeground(Color.WHITE);
        startVotingButton.setFocusPainted(false);
        startVotingButton.addActionListener(e -> startVoting());
        
        endVotingButton = new JButton("End Voting");
        endVotingButton.setBackground(new Color(255, 152, 0));
        endVotingButton.setForeground(Color.WHITE);
        endVotingButton.setFocusPainted(false);
        endVotingButton.addActionListener(e -> endVoting());
        
        revealCardsButton = new JButton("Reveal Cards");
        revealCardsButton.setBackground(new Color(33, 150, 243));
        revealCardsButton.setForeground(Color.WHITE);
        revealCardsButton.setFocusPainted(false);
        revealCardsButton.addActionListener(e -> revealCards());
        
        panel.add(startVotingButton);
        panel.add(endVotingButton);
        panel.add(revealCardsButton);
        
        return panel;
    }
    
    /**
     * Create estimate selection buttons
     */
    private void createEstimateButtons() {
        estimateButtonsPanel.removeAll();
        
        for (String value : estimateValues) {
            JButton button = new JButton(value);
            button.setPreferredSize(new Dimension(50, 40));
            button.setFont(new Font("Arial", Font.BOLD, 14));
            button.setBackground(Color.WHITE);
            button.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            button.setFocusPainted(false);
            
            button.addActionListener(e -> selectEstimate(value));
            
            estimateButtonsPanel.add(button);
        }
        
        estimateButtonsPanel.revalidate();
        estimateButtonsPanel.repaint();
    }
    
    /**
     * Select an estimate value
     * @param estimate The estimate value
     */
    private void selectEstimate(String estimate) {
        selectedEstimate = estimate;
        
        // Update button appearances
        for (Component comp : estimateButtonsPanel.getComponents()) {
            if (comp instanceof JButton) {
                JButton button = (JButton) comp;
                if (button.getText().equals(estimate)) {
                    button.setBackground(new Color(76, 175, 80));
                    button.setForeground(Color.WHITE);
                } else {
                    button.setBackground(Color.WHITE);
                    button.setForeground(Color.BLACK);
                }
            }
        }
        
        // Submit the estimate if voting is active
        if (playerService != null && playerService.getCurrentRoomId() != null) {
            PokerGameEngine room = roomManager.getRoom(playerService.getCurrentRoomId());
            if (room != null) {
                String currentStory = room.getCurrentStory();
                String gameState = room.getCurrentState().toString();
                
                System.out.println("DEBUG: Estimate selected: " + estimate);
                System.out.println("DEBUG: Current story: " + currentStory);
                System.out.println("DEBUG: Game state: " + gameState);
                
                if (currentStory != null && gameState.equals("VOTING")) {
                    playerService.submitEstimate(currentStory, estimate);
                    System.out.println("DEBUG: Estimate submitted successfully");
                } else {
                    String message = "Cannot submit estimate: ";
                    if (currentStory == null) {
                        message += "No story selected. ";
                    }
                    if (!gameState.equals("VOTING")) {
                        message += "Voting is not active (current state: " + gameState + ").";
                    }
                    JOptionPane.showMessageDialog(this, message, "Cannot Submit Estimate", JOptionPane.WARNING_MESSAGE);
                }
            }
        }
    }
    
    /**
     * Start voting on the current story
     */
    private void startVoting() {
        String story = storyField.getText().trim();
        if (story.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a story to vote on.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (playerService != null) {
            playerService.startVoting(story);
            clearEstimateSelection();
        }
    }
    
    /**
     * End voting on the current story
     */
    private void endVoting() {
        if (playerService != null) {
            PokerGameEngine room = roomManager.getRoom(playerService.getCurrentRoomId());
            if (room != null && room.getCurrentStory() != null) {
                playerService.endVoting(room.getCurrentStory());
            }
        }
    }
    
    /**
     * Reveal all cards
     */
    private void revealCards() {
        if (playerService != null) {
            PokerGameEngine room = roomManager.getRoom(playerService.getCurrentRoomId());
            if (room != null && room.getCurrentStory() != null) {
                Map<String, String> estimates = room.getCurrentEstimates();
                playerService.revealCards(room.getCurrentStory(), estimates);
            }
        }
    }
    
    /**
     * Leave the current room
     */
    private void leaveRoom() {
        int option = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to leave this room?",
            "Confirm Leave", JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION && playerService != null) {
            playerService.leaveRoom();
        }
    }
    
    /**
     * Clear estimate selection
     */
    private void clearEstimateSelection() {
        selectedEstimate = null;
        for (Component comp : estimateButtonsPanel.getComponents()) {
            if (comp instanceof JButton) {
                JButton button = (JButton) comp;
                button.setBackground(Color.WHITE);
                button.setForeground(Color.BLACK);
            }
        }
    }
    
    /**
     * Setup service listeners for real-time updates
     */
    private void setupServiceListeners() {
        if (playerService == null) {
            return;
        }
        
        playerService.addListener("gamePanel", (eventType, data) -> {
            SwingUtilities.invokeLater(() -> {
                switch (eventType) {
                    case "votingStartedByModerator":
                        clearEstimateSelection();
                        refreshGameState();
                        break;
                    case "votingEndedByModerator":
                    case "cardsRevealedByModerator":
                        refreshGameState();
                        break;
                    case "estimateReceived":
                        refreshGameState();
                        break;
                    case "playerJoined":
                    case "playerLeft":
                        refreshGameState();
                        break;
                }
            });
        });
    }
    
    /**
     * Refresh the game state display
     */
    public void refreshGameState() {
        if (playerService == null || playerService.getCurrentRoomId() == null) {
            return;
        }
        
        PokerGameEngine room = roomManager.getRoom(playerService.getCurrentRoomId());
        if (room == null) {
            return;
        }
        
        // Update room info
        roomInfoLabel.setText("Room: " + room.getRoomName() + " (" + room.getRoomId() + ")");
        
        // Update game state
        gameStateLabel.setText("State: " + room.getCurrentState().toString());
        
        // Update current story
        String currentStory = room.getCurrentStory();
        currentStoryLabel.setText(currentStory != null ? currentStory : "No story selected");
        
        if (currentStory != null) {
            storyField.setText(currentStory);
        }
        
        // Update players list
        StringBuilder playersText = new StringBuilder();
        for (Player player : room.getPlayers()) {
            playersText.append(player.getPlayerName());
            if (player.equals(room.getModerator())) {
                playersText.append(" (Moderator)");
            }
            if (player.hasVoted()) {
                playersText.append(" ✓");
            }
            if (!player.isConnected()) {
                playersText.append(" [Offline]");
            }
            playersText.append("\n");
        }
        playersArea.setText(playersText.toString());
        
        // Update results if cards are revealed
        if (room.getCurrentState().toString().equals("REVEALED")) {
            StringBuilder resultsText = new StringBuilder("Results for: " + currentStory + "\n\n");
            Map<String, String> estimates = room.getCurrentEstimates();
            for (Map.Entry<String, String> entry : estimates.entrySet()) {
                Player player = room.getPlayers().stream()
                    .filter(p -> p.getPlayerId().equals(entry.getKey()))
                    .findFirst().orElse(null);
                if (player != null) {
                    resultsText.append(player.getPlayerName()).append(": ").append(entry.getValue()).append("\n");
                }
            }
            resultsArea.setText(resultsText.toString());
        }
        
        // Update button states based on player role and game state
        boolean isModerator = room.getModerator().getPlayerId().equals(playerService.getCurrentPlayer().getPlayerId());
        String gameState = room.getCurrentState().toString();
        
        startVotingButton.setEnabled(isModerator && gameState.equals("WAITING"));
        endVotingButton.setEnabled(isModerator && gameState.equals("VOTING"));
        revealCardsButton.setEnabled(isModerator && gameState.equals("VOTING"));
        
        // Enable/disable estimate buttons based on voting state
        boolean votingActive = gameState.equals("VOTING");
        for (Component comp : estimateButtonsPanel.getComponents()) {
            comp.setEnabled(votingActive);
        }
        
        // Update the estimate panel title to show voting status
        if (estimateButtonsPanel.getBorder() instanceof TitledBorder) {
            TitledBorder border = (TitledBorder) estimateButtonsPanel.getBorder();
            if (votingActive) {
                border.setTitle("Select Your Estimate - Voting Active");
            } else {
                border.setTitle("Select Your Estimate - Waiting for Voting to Start");
            }
            estimateButtonsPanel.repaint();
        }
    }
}
