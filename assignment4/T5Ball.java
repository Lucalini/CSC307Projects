package assignment4;

import java.awt.*;
import java.awt.geom.Ellipse2D;

/**
 * T5Ball - Enhanced Ball class for MQTT-based Pong game
 * 
 * Responsibilities:
 * - Manages ball physics and movement
 * - Handles collision detection with paddles and walls
 * - Provides ball state for MQTT synchronization
 * - Supports enhanced visual effects and animations
 * 
 * Table: 5
 * Author: Luca Verweyen
 * 
 * @author @Lucalini
 * @version 1.0
 */
public class T5Ball {
    
    // Ball properties
    private double x, y;
    private double velocityX, velocityY;
    private double radius;
    private Color color;
    private boolean isVisible;
    
    // Enhanced properties for decorations
    private double bounceIntensity;
    private Color trailColor;
    private boolean hasTrail;
    private int trailLength;
    
    // Game field boundaries
    private int fieldWidth, fieldHeight;
    
    // Constants
    private static final double DEFAULT_SPEED = 5.0;
    private static final double MAX_SPEED = 12.0;
    
    /**
     * Constructor for T5Ball
     * @param x Initial x position
     * @param y Initial y position
     * @param fieldWidth Width of the game field
     * @param fieldHeight Height of the game field
     */
    public T5Ball(int x, int y, int fieldWidth, int fieldHeight) {
        this.x = x;
        this.y = y;
        this.fieldWidth = fieldWidth;
        this.fieldHeight = fieldHeight;
        this.radius = 10;
        this.color = Color.WHITE;
        this.isVisible = true;
        this.bounceIntensity = 1.0;
        this.trailColor = new Color(255, 255, 255, 100);
        this.hasTrail = false;
        this.trailLength = 5;
        
        // Initialize with random direction
        resetBall();
    }
    
    /**
     * Updates ball position based on velocity
     */
    public void update() {
        if (!isVisible) return;
        
        x += velocityX;
        y += velocityY;
        if (hasTrail) {
        }
    }
    
    public void render(Graphics2D g) {
        if (!isVisible) return;
        
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        GradientPaint gradient = new GradientPaint(
            (float)(x - radius), (float)(y - radius), color,
            (float)(x + radius), (float)(y + radius), color.darker()
        );
        g.setPaint(gradient);
        
        // Draw main ball
        Ellipse2D.Double ball = new Ellipse2D.Double(x - radius, y - radius, radius * 2, radius * 2);
        g.fill(ball);
        
        // Draw highlight
        g.setColor(Color.WHITE);
        Ellipse2D.Double highlight = new Ellipse2D.Double(x - radius + 2, y - radius + 2, radius, radius);
        g.fill(highlight);

        if (hasTrail) {
            drawTrail(g);
        }
    }
    
    private void drawTrail(Graphics2D g) {
        g.setColor(trailColor);
        for (int i = 1; i <= trailLength; i++) {
            double alpha = (double)(trailLength - i) / trailLength;
            Color trailColorWithAlpha = new Color(trailColor.getRed(), trailColor.getGreen(), 
                                                trailColor.getBlue(), (int)(alpha * 100));
            g.setColor(trailColorWithAlpha);
            
            double trailX = x - (velocityX * i * 2);
            double trailY = y - (velocityY * i * 2);
            double trailRadius = radius * alpha;
            
            Ellipse2D.Double trail = new Ellipse2D.Double(trailX - trailRadius, trailY - trailRadius, 
                                                        trailRadius * 2, trailRadius * 2);
            g.fill(trail);
        }
    }
    
    public boolean checkWallCollision() {
        boolean collision = false;
        if (y - radius <= 0 || y + radius >= fieldHeight) {
            velocityY = -velocityY;
            y = (y - radius <= 0) ? radius : fieldHeight - radius;
            collision = true;
            bounceIntensity = 1.2;
        }
        
        return collision;
    }
    
    /**
     * Checks collision with paddle
     * @param paddleX Paddle x position
     * @param paddleY Paddle y position
     * @param paddleWidth Paddle width
     * @param paddleHeight Paddle height
     * @return true if collision occurred
     */
    public boolean checkPaddleCollision(double paddleX, double paddleY, double paddleWidth, double paddleHeight) {
        if (x + radius >= paddleX && x - radius <= paddleX + paddleWidth &&
            y + radius >= paddleY && y - radius <= paddleY + paddleHeight) {
            
            double hitPos = (y - paddleY) / paddleHeight;
            double angle = (hitPos - 0.5) * Math.PI / 3; // -30 to +30 degrees
            
            double speed = Math.sqrt(velocityX * velocityX + velocityY * velocityY);
            velocityX = Math.cos(angle) * speed * (velocityX > 0 ? -1 : 1);
            velocityY = Math.sin(angle) * speed;
            speed *= 1.05;
            if (speed > MAX_SPEED) speed = MAX_SPEED;
            
            double speedRatio = speed / Math.sqrt(velocityX * velocityX + velocityY * velocityY);
            velocityX *= speedRatio;
            velocityY *= speedRatio;
            
            bounceIntensity = 1.5;
            return true;
        }
        return false;
    }
    
    public void resetBall() {
        x = fieldWidth / 2.0;
        y = fieldHeight / 2.0;
        
        // Random direction
        double angle = (Math.random() - 0.5) * Math.PI / 2; // -45 to +45 degrees
        double speed = DEFAULT_SPEED + Math.random() * 2; // Add some variation
        
        velocityX = Math.cos(angle) * (Math.random() > 0.5 ? speed : -speed);
        velocityY = Math.sin(angle) * speed;
        
        bounceIntensity = 1.0;
    }
    
    public void setTrailEnabled(boolean enabled) {
        this.hasTrail = enabled;
    }
    
    public void setColor(Color color) {
        this.color = color;
    }

    public void setVisible(boolean visible) {
        this.isVisible = visible;
    }
    
    public double getX() {
        return x;
    }
    
    /**
     * Gets current y position
     * @return y position
     */
    public double getY() {
        return y;
    }
    
    /**
     * Gets current x velocity
     * @return x velocity
     */
    public double getVelocityX() {
        return velocityX;
    }
    
    /**
     * Gets current y velocity
     * @return y velocity
     */
    public double getVelocityY() {
        return velocityY;
    }
    
    /**
     * Gets ball radius
     * @return radius
     */
    public double getRadius() {
        return radius;
    }
    
    public double getBounceIntensity() {
        return bounceIntensity;
    }
    
    /**
     * Decreases bounce intensity over time
     */
    public void decayBounceIntensity() {
        if (bounceIntensity > 1.0) {
            bounceIntensity *= 0.95;
        }
    }
    
    public int checkOutOfBounds() {
        if (x < 0) return -1;
        if (x > fieldWidth) return 1;
        return 0;
    }
    
    public BallState getState() {
        return new BallState(x, y, velocityX, velocityY, color.getRGB(), isVisible);
    }
    
    public void setState(BallState state) {
        this.x = state.x;
        this.y = state.y;
        this.velocityX = state.velocityX;
        this.velocityY = state.velocityY;
        this.color = new Color(state.colorRGB);
        this.isVisible = state.isVisible;
    }
    
    /**
     * Inner class for serializable ball state
     */
    public static class BallState implements java.io.Serializable {
        public double x, y;
        public double velocityX, velocityY;
        public int colorRGB;
        public boolean isVisible;
        
        public BallState(double x, double y, double velocityX, double velocityY, int colorRGB, boolean isVisible) {
            this.x = x;
            this.y = y;
            this.velocityX = velocityX;
            this.velocityY = velocityY;
            this.colorRGB = colorRGB;
            this.isVisible = isVisible;
        }
    }
}
