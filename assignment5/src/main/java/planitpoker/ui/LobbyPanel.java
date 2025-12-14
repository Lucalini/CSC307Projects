package planitpoker.ui;

import planitpoker.game.PokerGameEngine;
import planitpoker.service.PlayerService;
import planitpoker.service.GameRoomManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;
import java.util.UUID;

/**
 * Lobby panel for room management and discovery.
 * Allows creating new rooms and joining existing ones.
 * 
 * @author Luca Verweyen (@Lucalini)
 */
public class LobbyPanel extends JPanel {
    
    private final MainFrame mainFrame;
    
    // Services
    private PlayerService playerService;
    private GameRoomManager roomManager;
    
    // UI Components
    private JLabel welcomeLabel;
    private JTable roomTable;
    private DefaultTableModel roomTableModel;
    private JButton createRoomButton;
    private JButton joinRoomButton;
    private JButton refreshButton;
    private JTextField roomNameField;
    
    /**
     * Constructor for LobbyPanel
     * @param mainFrame The main application frame
     */
    public LobbyPanel(MainFrame mainFrame) {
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
        updateWelcomeLabel();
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
        
        // Center panel with room list
        JPanel centerPanel = createCenterPanel();
        add(centerPanel, BorderLayout.CENTER);
        
        // Bottom panel with actions
        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Create the header panel
     * @return JPanel with header components
     */
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(63, 81, 181));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        welcomeLabel = new JLabel("Welcome to PlanIT Poker Lobby");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 20));
        welcomeLabel.setForeground(Color.WHITE);
        
        JLabel instructionLabel = new JLabel("Create a new room or join an existing one to start planning!");
        instructionLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        instructionLabel.setForeground(Color.WHITE);
        
        panel.add(welcomeLabel, BorderLayout.CENTER);
        panel.add(instructionLabel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    /**
     * Create the center panel with room list
     * @return JPanel with room list components
     */
    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Room list title
        JLabel titleLabel = new JLabel("Active Rooms");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        // Room table
        String[] columnNames = {"Room Name", "Room ID", "Players", "Status", "Moderator"};
        roomTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        roomTable = new JTable(roomTableModel);
        roomTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        roomTable.setRowHeight(25);
        roomTable.getTableHeader().setReorderingAllowed(false);
        
        JScrollPane scrollPane = new JScrollPane(roomTable);
        scrollPane.setPreferredSize(new Dimension(600, 200));
        
        // Refresh button
        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshRoomList());
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.add(titleLabel, BorderLayout.WEST);
        titlePanel.add(refreshButton, BorderLayout.EAST);
        
        panel.add(titlePanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Create the bottom panel with action buttons
     * @return JPanel with action components
     */
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Create room panel
        JPanel createPanel = createCreateRoomPanel();
        
        // Join room panel
        JPanel joinPanel = createJoinRoomPanel();
        
        panel.add(createPanel, BorderLayout.WEST);
        panel.add(joinPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    /**
     * Create the room creation panel
     * @return JPanel with room creation components
     */
    private JPanel createCreateRoomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        JLabel label = new JLabel("Room Name:");
        roomNameField = new JTextField(15);
        createRoomButton = new JButton("Create Room");
        createRoomButton.setBackground(new Color(76, 175, 80));
        createRoomButton.setForeground(Color.WHITE);
        createRoomButton.setFocusPainted(false);
        createRoomButton.addActionListener(e -> createRoom());
        
        panel.add(label);
        panel.add(roomNameField);
        panel.add(createRoomButton);
        
        return panel;
    }
    
    /**
     * Create the join room panel
     * @return JPanel with join room components
     */
    private JPanel createJoinRoomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        joinRoomButton = new JButton("Join Selected Room");
        joinRoomButton.setBackground(new Color(33, 150, 243));
        joinRoomButton.setForeground(Color.WHITE);
        joinRoomButton.setFocusPainted(false);
        joinRoomButton.addActionListener(e -> joinSelectedRoom());
        
        panel.add(joinRoomButton);
        
        return panel;
    }
    
    /**
     * Update the welcome label with player name
     */
    private void updateWelcomeLabel() {
        if (playerService != null && welcomeLabel != null) {
            String playerName = playerService.getCurrentPlayer().getPlayerName();
            welcomeLabel.setText("Welcome, " + playerName + "!");
        }
    }
    
    /**
     * Refresh the room list
     */
    public void refreshRoomList() {
        roomTableModel.setRowCount(0);
        
        Map<String, PokerGameEngine> rooms = roomManager.getAllRooms();
        System.out.println("DEBUG: Refreshing room list, found " + rooms.size() + " rooms");
        
        for (PokerGameEngine room : rooms.values()) {
            System.out.println("DEBUG: Adding room: " + room.getRoomName() + " (" + room.getRoomId() + ")");
            Object[] row = {
                room.getRoomName(),
                room.getRoomId(),
                room.getPlayers().size(),
                room.getCurrentState().toString(),
                room.getModerator().getPlayerName()
            };
            roomTableModel.addRow(row);
        }
        
        if (rooms.isEmpty()) {
            System.out.println("DEBUG: No rooms found, showing empty message");
            Object[] emptyRow = {"No active rooms", "", "", "", ""};
            roomTableModel.addRow(emptyRow);
        }
        
        roomTable.revalidate();
        roomTable.repaint();
    }
    
    /**
     * Create a new room
     */
    private void createRoom() {
        String roomName = roomNameField.getText().trim();
        
        if (roomName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a room name.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (roomName.length() < 3) {
            JOptionPane.showMessageDialog(this, "Room name must be at least 3 characters long.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String roomId = UUID.randomUUID().toString().substring(0, 8);
        
        try {
            boolean created = roomManager.createRoom(roomId, roomName, playerService.getCurrentPlayer());
            
            if (created) {
                playerService.createRoom(roomId, roomName);
                roomNameField.setText("");
                JOptionPane.showMessageDialog(this, "Room created successfully! Room ID: " + roomId, "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to create room. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error creating room: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Join the selected room
     */
    private void joinSelectedRoom() {
        int selectedRow = roomTable.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a room to join.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String roomId = (String) roomTableModel.getValueAt(selectedRow, 1);
        
        if (roomId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cannot join this room.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            boolean joined = roomManager.joinRoom(roomId, playerService.getCurrentPlayer());
            
            if (joined) {
                playerService.joinRoom(roomId);
                JOptionPane.showMessageDialog(this, "Joined room successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to join room. Room may be full or closed.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error joining room: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Setup service listeners for real-time updates
     */
    private void setupServiceListeners() {
        if (playerService == null) {
            return;
        }
        
        playerService.addListener("lobbyPanel", (eventType, data) -> {
            SwingUtilities.invokeLater(() -> {
                switch (eventType) {
                    case "roomCreatedByOther":
                        System.out.println("Room created by another player - refreshing list");
                        refreshRoomList();
                        break;
                    case "playerJoined":
                    case "playerLeft":
                        System.out.println("Player activity detected - refreshing list");
                        refreshRoomList();
                        break;
                }
            });
        });
    }
}
