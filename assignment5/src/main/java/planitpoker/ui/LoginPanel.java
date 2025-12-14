package planitpoker.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.UUID;

/**
 * Login panel for user authentication and player setup.
 * Handles player name input and connection establishment.
 * 
 * @author Luca Verweyen (@Lucalini)
 */
public class LoginPanel extends JPanel {
    
    private final MainFrame mainFrame;
    
    // UI Components
    private JTextField playerNameField;
    private JButton loginButton;
    private JLabel statusLabel;
    
    /**
     * Constructor for LoginPanel
     * @param mainFrame The main application frame
     */
    public LoginPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initializeUI();
    }
    
    /**
     * Initialize the user interface
     */
    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        // Title panel
        JPanel titlePanel = createTitlePanel();
        add(titlePanel, BorderLayout.NORTH);
        
        // Login form panel
        JPanel formPanel = createFormPanel();
        add(formPanel, BorderLayout.CENTER);
        
        // Status panel
        JPanel statusPanel = createStatusPanel();
        add(statusPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Create the title panel
     * @return JPanel with title components
     */
    private JPanel createTitlePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(63, 81, 181));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));
        
        JLabel titleLabel = new JLabel("PlanIT Poker");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel subtitleLabel = new JLabel("Distributed Planning Tool for Agile Teams");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitleLabel.setForeground(Color.WHITE);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        panel.setLayout(new BorderLayout());
        panel.add(titleLabel, BorderLayout.CENTER);
        panel.add(subtitleLabel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    /**
     * Create the login form panel
     * @return JPanel with form components
     */
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Player name label
        JLabel nameLabel = new JLabel("Player Name:");
        nameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(nameLabel, gbc);
        
        // Player name field
        playerNameField = new JTextField(20);
        playerNameField.setFont(new Font("Arial", Font.PLAIN, 14));
        playerNameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        playerNameField.addActionListener(e -> attemptLogin());
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(playerNameField, gbc);
        
        // Login button
        loginButton = new JButton("Join Game");
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setBackground(new Color(76, 175, 80));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setPreferredSize(new Dimension(120, 40));
        loginButton.addActionListener(e -> attemptLogin());
        
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(loginButton, gbc);
        
        // Instructions
        JTextArea instructionsArea = new JTextArea(
            "Enter your name to join a PlanIT Poker session. You can either:\\n" +
            "• Create a new room as a moderator\\n" +
            "• Join an existing room as a participant\\n\\n" +
            "The system uses MQTT for real-time distributed communication."
        );
        instructionsArea.setFont(new Font("Arial", Font.PLAIN, 12));
        instructionsArea.setForeground(Color.GRAY);
        instructionsArea.setBackground(Color.WHITE);
        instructionsArea.setEditable(false);
        instructionsArea.setWrapStyleWord(true);
        instructionsArea.setLineWrap(true);
        instructionsArea.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(instructionsArea, gbc);
        
        return panel;
    }
    
    /**
     * Create the status panel
     * @return JPanel with status components
     */
    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        statusLabel = new JLabel("Ready to connect...");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusLabel.setForeground(Color.GRAY);
        
        panel.add(statusLabel);
        
        return panel;
    }
    
    /**
     * Attempt to login with the entered player name
     */
    private void attemptLogin() {
        String playerName = playerNameField.getText().trim();
        
        if (playerName.isEmpty()) {
            showError("Please enter a player name.");
            return;
        }
        
        if (playerName.length() < 2) {
            showError("Player name must be at least 2 characters long.");
            return;
        }
        
        if (playerName.length() > 30) {
            showError("Player name must be 30 characters or less.");
            return;
        }
        
        // Disable the button and show connecting status
        loginButton.setEnabled(false);
        statusLabel.setText("Connecting...");
        statusLabel.setForeground(Color.BLUE);
        
        // Generate a unique player ID
        String playerId = UUID.randomUUID().toString();
        
        // Simulate connection delay and then proceed
        SwingUtilities.invokeLater(() -> {
            try {
                mainFrame.onLoginSuccess(playerId, playerName);
                statusLabel.setText("Connected successfully!");
                statusLabel.setForeground(new Color(76, 175, 80));
            } catch (Exception e) {
                showError("Failed to connect: " + e.getMessage());
                loginButton.setEnabled(true);
            }
        });
    }
    
    /**
     * Show an error message
     * @param message The error message to display
     */
    private void showError(String message) {
        statusLabel.setText(message);
        statusLabel.setForeground(Color.RED);
        
        // Clear error message after 5 seconds
        Timer timer = new Timer(5000, e -> {
            statusLabel.setText("Ready to connect...");
            statusLabel.setForeground(Color.GRAY);
        });
        timer.setRepeats(false);
        timer.start();
    }
    
    /**
     * Reset the login panel to initial state
     */
    public void reset() {
        playerNameField.setText("");
        loginButton.setEnabled(true);
        statusLabel.setText("Ready to connect...");
        statusLabel.setForeground(Color.GRAY);
        playerNameField.requestFocus();
    }
}
