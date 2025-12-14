package assignment4;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;

/**
 * T5Game - Main game controller class
 * 
 * Responsibilities:
 * - Manages the overall game state and flow
 * - Coordinates between all game components
 * - Handles user input and game events
 * - Manages game timing and updates
 * - Integrates MQTT communication
 * 
 * Table: 5
 * Author: Luca Verweyen
 * 
 * @author @Lucalini
 * @version 1.0
 */
public class T5Game extends JPanel implements ActionListener, KeyListener, MouseMotionListener {
    
    // Game components
    private T5Ball ball;
    private T5Field field;
    private T5Fans fans;
    private T5ChatHandler chatHandler;
    private T5ScoreDecorator scoreDecorator;
    private T5Subscriber mqttSubscriber;
    private T5Publisher mqttPublisher;
    
    // Game state
    private boolean gameRunning;
    private boolean gamePaused;
    private int player1Score;
    private int player2Score;
    private int maxScore;
    private int playerNumber; // 1 or 2
    
    // Paddles
    private Paddle player1Paddle;
    private Paddle player2Paddle;
    
    // Game timing
    private Timer gameTimer;
    private static final int FPS = 60;
    private static final int TIMER_DELAY = 1000 / FPS;
    
    // Game dimensions
    private static final int GAME_WIDTH = 800;
    private static final int GAME_HEIGHT = 600;
    private static final int PADDLE_WIDTH = 15;
    private static final int PADDLE_HEIGHT = 80;
    private static final int PADDLE_SPEED = 5;
    
    // MQTT topics
    private static final String TOPIC_BALL_STATE = "pong/ball/state";
    private static final String TOPIC_PADDLE_MOVEMENT = "pong/paddle/movement";
    private static final String TOPIC_SCORE_UPDATE = "pong/score/update";
    private static final String TOPIC_CHAT_MESSAGE = "pong/chat/message";
    private static final String TOPIC_GAME_STATE = "pong/game/state";
    
    /**
     * Constructor for T5Game
     * @param playerNumber Player number (1 or 2)
     */
    public T5Game(int playerNumber) {
        this.playerNumber = playerNumber;
        this.maxScore = 5;
        this.gameRunning = false;
        this.gamePaused = false;
        this.player1Score = 0;
        this.player2Score = 0;
        
        // Initialize components
        initializeComponents();
        setupUI();
        setupEventHandlers();
        
        // Initialize MQTT
        initializeMQTT();
    }
    
    /**
     * Initializes game components
     */
    private void initializeComponents() {
        // Initialize field
        field = new T5Field(GAME_WIDTH, GAME_HEIGHT);
        
        // Initialize ball
        ball = new T5Ball(GAME_WIDTH / 2, GAME_HEIGHT / 2, GAME_WIDTH, GAME_HEIGHT);
        
        // Initialize fans
        fans = new T5Fans(GAME_WIDTH, GAME_HEIGHT);
        
        // Initialize chat handler
        chatHandler = new T5ChatHandler();
        
        // Initialize score decorator
        scoreDecorator = new T5ScoreDecorator();
        
        // Initialize paddles
        player1Paddle = new Paddle(20, GAME_HEIGHT / 2 - PADDLE_HEIGHT / 2, 
                                  PADDLE_WIDTH, PADDLE_HEIGHT, Color.BLUE);
        player2Paddle = new Paddle(GAME_WIDTH - 35, GAME_HEIGHT / 2 - PADDLE_HEIGHT / 2, 
                                  PADDLE_WIDTH, PADDLE_HEIGHT, Color.RED);
    }
    
    /**
     * Sets up the UI
     */
    private void setupUI() {
        setPreferredSize(new Dimension(GAME_WIDTH, GAME_HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        requestFocusInWindow();
    }
    
    /**
     * Sets up event handlers
     */
    private void setupEventHandlers() {
        addKeyListener(this);
        addMouseMotionListener(this);
        
        // Initialize game timer
        gameTimer = new Timer(TIMER_DELAY, this);
    }
    
    /**
     * Initializes MQTT components
     */
    private void initializeMQTT() {
        try {
            mqttSubscriber = new T5Subscriber(this);
            mqttPublisher = new T5Publisher();
            
            // Subscribe to relevant topics
            mqttSubscriber.subscribe(TOPIC_BALL_STATE);
            mqttSubscriber.subscribe(TOPIC_PADDLE_MOVEMENT);
            mqttSubscriber.subscribe(TOPIC_SCORE_UPDATE);
            mqttSubscriber.subscribe(TOPIC_CHAT_MESSAGE);
            mqttSubscriber.subscribe(TOPIC_GAME_STATE);
            
        } catch (Exception e) {
            System.err.println("Failed to initialize MQTT: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Starts the game
     */
    public void startGame() {
        if (!gameRunning) {
            gameRunning = true;
            gamePaused = false;
            gameTimer.start();
            
            // Publish game start event
            publishGameState("GAME_START");
        }
    }
    
    /**
     * Stops the game
     */
    public void stopGame() {
        gameRunning = false;
        gameTimer.stop();
        
        // Publish game stop event
        publishGameState("GAME_STOP");
    }
    
    /**
     * Pauses the game
     */
    public void pauseGame() {
        gamePaused = !gamePaused;
        
        if (gamePaused) {
            gameTimer.stop();
            publishGameState("GAME_PAUSE");
        } else {
            gameTimer.start();
            publishGameState("GAME_RESUME");
        }
    }
    
    /**
     * Resets the game
     */
    public void resetGame() {
        player1Score = 0;
        player2Score = 0;
        ball.resetBall();
        player1Paddle.reset();
        player2Paddle.reset();
        fans.setReaction(T5Fans.FanReaction.NEUTRAL);
        scoreDecorator.clearDecorations();
        
        publishGameState("GAME_RESET");
    }
    
    /**
     * Main game update loop
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameRunning || gamePaused) return;
        
        updateGame();
        repaint();
    }
    
    /**
     * Updates all game components
     */
    private void updateGame() {
        // Update ball
        ball.update();
        
        // Check wall collisions
        if (ball.checkWallCollision()) {
            fans.triggerExcitingMoment();
        }
        
        // Check paddle collisions
        if (ball.checkPaddleCollision(player1Paddle.getX(), player1Paddle.getY(), 
                                     player1Paddle.getWidth(), player1Paddle.getHeight())) {
            fans.triggerCheering();
            scoreDecorator.addPaddleHitEffect(player1Paddle.getX(), player1Paddle.getY());
        }
        
        if (ball.checkPaddleCollision(player2Paddle.getX(), player2Paddle.getY(), 
                                     player2Paddle.getWidth(), player2Paddle.getHeight())) {
            fans.triggerCheering();
            scoreDecorator.addPaddleHitEffect(player2Paddle.getX(), player2Paddle.getY());
        }
        
        // Check for scoring
        int outOfBounds = ball.checkOutOfBounds();
        if (outOfBounds != 0) {
            handleScoring(outOfBounds);
        }
        
        // Update fans
        fans.update();
        
        // Update score decorator
        scoreDecorator.update();
        
        // Update field decorations
        field.updateDecorations();
        
        // Publish ball state
        if (mqttPublisher != null) {
            T5Ball.BallState ballState = ball.getState();
            mqttPublisher.publishBallState(ballState);
        }
        
        // Decay ball bounce intensity
        ball.decayBounceIntensity();
    }
    
    /**
     * Handles scoring events
     * @param side Side that scored (-1 for left, 1 for right)
     */
    private void handleScoring(int side) {
        if (side == -1) {
            player2Score++;
            fans.triggerScoreCelebration(2);
        } else {
            player1Score++;
            fans.triggerScoreCelebration(1);
        }
        
        // Add score decoration
        scoreDecorator.addScoreEffect(side == -1 ? 2 : 1, player1Score, player2Score);
        
        // Publish score update
        publishScoreUpdate();
        
        // Check for game end
        if (player1Score >= maxScore || player2Score >= maxScore) {
            endGame();
        } else {
            // Reset ball for next round
            ball.resetBall();
        }
    }
    
    /**
     * Ends the game
     */
    private void endGame() {
        gameRunning = false;
        gameTimer.stop();
        
        int winner = (player1Score >= maxScore) ? 1 : 2;
        fans.triggerScoreCelebration(winner);
        scoreDecorator.addGameEndEffect(winner);
        
        publishGameState("GAME_END:" + winner);
    }
    
    /**
     * Renders the game
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        // Render field
        field.render(g2d);
        
        // Render paddles
        player1Paddle.render(g2d);
        player2Paddle.render(g2d);
        
        // Render ball
        ball.render(g2d);
        
        // Render fans
        fans.render(g2d);
        
        // Render score decorator
        scoreDecorator.render(g2d);
        
        // Render UI elements
        renderUI(g2d);
        
        // Render chat
        chatHandler.render(g2d);
    }
    
    /**
     * Renders UI elements
     * @param g Graphics2D context
     */
    private void renderUI(Graphics2D g) {
        // Draw scores
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.drawString("Player 1: " + player1Score, 50, 50);
        g.drawString("Player 2: " + player2Score, GAME_WIDTH - 150, 50);
        
        // Draw pause indicator
        if (gamePaused) {
            g.setColor(new Color(255, 255, 0, 150));
            g.fillRect(GAME_WIDTH / 2 - 100, GAME_HEIGHT / 2 - 30, 200, 60);
            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("PAUSED", GAME_WIDTH / 2 - 50, GAME_HEIGHT / 2 + 5);
        }
        
        // Draw game over screen
        if (!gameRunning && (player1Score >= maxScore || player2Score >= maxScore)) {
            int winner = (player1Score >= maxScore) ? 1 : 2;
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, GAME_WIDTH, GAME_HEIGHT);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 36));
            String winnerText = "Player " + winner + " Wins!";
            FontMetrics fm = g.getFontMetrics();
            g.drawString(winnerText, GAME_WIDTH / 2 - fm.stringWidth(winnerText) / 2, GAME_HEIGHT / 2);
        }
    }
    
    /**
     * Handles key presses
     */
    @Override
    public void keyPressed(KeyEvent e) {
        if (!gameRunning) return; // Only allow movement when game is running
        
        switch (e.getKeyCode()) {
            case KeyEvent.VK_SPACE:
                if (gameRunning) {
                    pauseGame();
                } else {
                    startGame();
                }
                break;
            case KeyEvent.VK_R:
                resetGame();
                break;
            case KeyEvent.VK_ESCAPE:
                stopGame();
                break;
            case KeyEvent.VK_W:
                if (playerNumber == 1) {
                    player1Paddle.moveUp();
                    publishPaddleMovement(1, player1Paddle.getY());
                }
                break;
            case KeyEvent.VK_S:
                if (playerNumber == 1) {
                    player1Paddle.moveDown();
                    publishPaddleMovement(1, player1Paddle.getY());
                }
                break;
            case KeyEvent.VK_UP:
                if (playerNumber == 2) {
                    player2Paddle.moveUp();
                    publishPaddleMovement(2, player2Paddle.getY());
                }
                break;
            case KeyEvent.VK_DOWN:
                if (playerNumber == 2) {
                    player2Paddle.moveDown();
                    publishPaddleMovement(2, player2Paddle.getY());
                }
                break;
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
        // Handle key releases if needed
    }
    
    @Override
    public void keyTyped(KeyEvent e) {
        // Handle key typing if needed
    }
    
    /**
     * Handles mouse movement for paddle control
     */
    @Override
    public void mouseMoved(MouseEvent e) {
        if (!gameRunning) return;
        
        int mouseY = e.getY();
        
        if (playerNumber == 1) {
            player1Paddle.setY(mouseY - PADDLE_HEIGHT / 2);
            publishPaddleMovement(1, player1Paddle.getY());
        } else if (playerNumber == 2) {
            player2Paddle.setY(mouseY - PADDLE_HEIGHT / 2);
            publishPaddleMovement(2, player2Paddle.getY());
        }
    }
    
    @Override
    public void mouseDragged(MouseEvent e) {
        mouseMoved(e);
    }
    
    
    /**
     * Publishes paddle movement via MQTT
     */
    private void publishPaddleMovement(int player, double y) {
        if (mqttPublisher != null) {
            String message = player + ":" + y;
            mqttPublisher.publish(TOPIC_PADDLE_MOVEMENT, message);
        }
    }
    
    /**
     * Publishes score update via MQTT
     */
    private void publishScoreUpdate() {
        if (mqttPublisher != null) {
            String message = player1Score + ":" + player2Score;
            mqttPublisher.publish(TOPIC_SCORE_UPDATE, message);
        }
    }
    
    /**
     * Publishes game state via MQTT
     */
    private void publishGameState(String state) {
        if (mqttPublisher != null) {
            mqttPublisher.publish(TOPIC_GAME_STATE, state);
        }
    }
    
    /**
     * Handles incoming MQTT messages
     */
    public void handleMQTTMessage(String topic, String message) {
        switch (topic) {
            case TOPIC_BALL_STATE:
                // Handle ball state update
                break;
            case TOPIC_PADDLE_MOVEMENT:
                handlePaddleMovement(message);
                break;
            case TOPIC_SCORE_UPDATE:
                handleScoreUpdate(message);
                break;
            case TOPIC_CHAT_MESSAGE:
                chatHandler.addMessage(message);
                break;
            case TOPIC_GAME_STATE:
                handleGameStateUpdate(message);
                break;
        }
    }
    
    /**
     * Handles paddle movement from MQTT
     */
    private void handlePaddleMovement(String message) {
        String[] parts = message.split(":");
        if (parts.length == 2) {
            int player = Integer.parseInt(parts[0]);
            double y = Double.parseDouble(parts[1]);
            
            if (player == 1) {
                player1Paddle.setY(y);
            } else if (player == 2) {
                player2Paddle.setY(y);
            }
        }
    }
    
    /**
     * Handles score update from MQTT
     */
    private void handleScoreUpdate(String message) {
        String[] parts = message.split(":");
        if (parts.length == 2) {
            player1Score = Integer.parseInt(parts[0]);
            player2Score = Integer.parseInt(parts[1]);
        }
    }
    
    /**
     * Handles game state update from MQTT
     */
    private void handleGameStateUpdate(String message) {
        if (message.equals("GAME_START")) {
            startGame();
        } else if (message.equals("GAME_STOP")) {
            stopGame();
        } else if (message.equals("GAME_PAUSE")) {
            pauseGame();
        } else if (message.equals("GAME_RESUME")) {
            pauseGame(); // Toggle pause
        } else if (message.equals("GAME_RESET")) {
            resetGame();
        }
    }
    
    /**
     * Sends a chat message
     */
    public void sendChatMessage(String message) {
        if (mqttPublisher != null) {
            String fullMessage = "Player " + playerNumber + ": " + message;
            mqttPublisher.publish(TOPIC_CHAT_MESSAGE, fullMessage);
            chatHandler.addMessage(fullMessage);
        }
    }
    
    /**
     * Gets current game state
     */
    public GameState getGameState() {
        return new GameState(player1Score, player2Score, gameRunning, gamePaused, 
                           player1Paddle.getY(), player2Paddle.getY());
    }
    
    /**
     * Inner class for paddle
     */
    private static class Paddle {
        private double x, y;
        private int width, height;
        private Color color;
        private double originalY;
        
        public Paddle(double x, double y, int width, int height, Color color) {
            this.x = x;
            this.y = y;
            this.originalY = y;
            this.width = width;
            this.height = height;
            this.color = color;
        }
        
        public void moveUp() {
            y = Math.max(0, y - PADDLE_SPEED);
        }
        
        public void moveDown() {
            y = Math.min(600 - height, y + PADDLE_SPEED);
        }
        
        public void setY(double y) {
            this.y = Math.max(0, Math.min(600 - height, y));
        }
        
        public void reset() {
            y = originalY;
        }
        
        public void render(Graphics2D g) {
            g.setColor(color);
            g.fillRect((int)x, (int)y, width, height);
            
            // Add highlight
            g.setColor(color.brighter());
            g.fillRect((int)x, (int)y, width / 3, height);
        }
        
        public double getX() { return x; }
        public double getY() { return y; }
        public int getWidth() { return width; }
        public int getHeight() { return height; }
    }
    
    /**
     * Inner class for game state
     */
    public static class GameState implements java.io.Serializable {
        public int player1Score, player2Score;
        public boolean gameRunning, gamePaused;
        public double player1PaddleY, player2PaddleY;
        
        public GameState(int player1Score, int player2Score, boolean gameRunning, 
                        boolean gamePaused, double player1PaddleY, double player2PaddleY) {
            this.player1Score = player1Score;
            this.player2Score = player2Score;
            this.gameRunning = gameRunning;
            this.gamePaused = gamePaused;
            this.player1PaddleY = player1PaddleY;
            this.player2PaddleY = player2PaddleY;
        }
    }
}
