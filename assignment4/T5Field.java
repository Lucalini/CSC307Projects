package assignment4;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * T5Field - Game field management and rendering class
 * 
 * Responsibilities:
 * - Manages the game field boundaries and layout
 * - Renders the field background, center line, and boundaries
 * - Handles field decorations and visual effects
 * - Manages field dimensions and collision boundaries
 * 
 * Table: 5
 * Author: Luca Verweyen
 * 
 * @author @Lucalini
 * @version 1.0
 */
public class T5Field {
    
    // Field dimensions
    private int width, height;
    private int centerX, centerY;
    
    // Visual properties
    private Color backgroundColor;
    private Color centerLineColor;
    private Color boundaryColor;
    private boolean showCenterLine;
    private boolean showBoundaries;
    
    // Decorative elements
    private List<FieldDecoration> decorations;
    private boolean showGrid;
    private int gridSize;
    
    // Field zones for different effects
    private Rectangle leftZone, rightZone, centerZone;
    
    /**
     * Constructor for T5Field
     * @param width Field width
     * @param height Field height
     */
    public T5Field(int width, int height) {
        this.width = width;
        this.height = height;
        this.centerX = width / 2;
        this.centerY = height / 2;
        
        // Initialize colors
        this.backgroundColor = new Color(20, 20, 40); // Dark blue
        this.centerLineColor = new Color(255, 255, 255, 150);
        this.boundaryColor = new Color(100, 100, 100);
        
        // Initialize visual settings
        this.showCenterLine = true;
        this.showBoundaries = true;
        this.showGrid = false;
        this.gridSize = 50;
        
        // Initialize decorations
        this.decorations = new ArrayList<>();
        
        // Initialize field zones
        initializeZones();
    }
    
    /**
     * Initializes field zones for different effects
     */
    private void initializeZones() {
        int zoneWidth = width / 3;
        this.leftZone = new Rectangle(0, 0, zoneWidth, height);
        this.rightZone = new Rectangle(width - zoneWidth, 0, zoneWidth, height);
        this.centerZone = new Rectangle(zoneWidth, 0, zoneWidth, height);
    }
    
    /**
     * Renders the complete field
     * @param g Graphics2D context
     */
    public void render(Graphics2D g) {
        // Enable anti-aliasing
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw background
        drawBackground(g);
        
        // Draw grid if enabled
        if (showGrid) {
            drawGrid(g);
        }
        
        // Draw center line
        if (showCenterLine) {
            drawCenterLine(g);
        }
        
        // Draw boundaries
        if (showBoundaries) {
            drawBoundaries(g);
        }
        
        // Draw decorations
        drawDecorations(g);
    }
    
    /**
     * Draws the field background
     * @param g Graphics2D context
     */
    private void drawBackground(Graphics2D g) {
        // Create gradient background
        GradientPaint gradient = new GradientPaint(
            0, 0, backgroundColor,
            width, height, backgroundColor.darker()
        );
        g.setPaint(gradient);
        g.fillRect(0, 0, width, height);
        
        // Add subtle pattern
        g.setColor(new Color(255, 255, 255, 10));
        for (int i = 0; i < width; i += 20) {
            for (int j = 0; j < height; j += 20) {
                if ((i + j) % 40 == 0) {
                    g.fillOval(i, j, 2, 2);
                }
            }
        }
    }
    
    /**
     * Draws the center line
     * @param g Graphics2D context
     */
    private void drawCenterLine(Graphics2D g) {
        g.setColor(centerLineColor);
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        // Draw dashed center line
        float[] dashPattern = {10, 10};
        BasicStroke dashedStroke = new BasicStroke(2, BasicStroke.CAP_ROUND, 
                                                 BasicStroke.JOIN_ROUND, 1.0f, dashPattern, 0);
        g.setStroke(dashedStroke);
        g.drawLine(centerX, 0, centerX, height);
        
        // Reset stroke
        g.setStroke(new BasicStroke(1));
    }
    
    /**
     * Draws field boundaries
     * @param g Graphics2D context
     */
    private void drawBoundaries(Graphics2D g) {
        g.setColor(boundaryColor);
        g.setStroke(new BasicStroke(3));
        
        // Top and bottom boundaries
        g.drawLine(0, 0, width, 0);
        g.drawLine(0, height - 1, width, height - 1);
        
        // Side boundaries (optional)
        g.drawLine(0, 0, 0, height);
        g.drawLine(width - 1, 0, width - 1, height);
    }
    
    /**
     * Draws grid pattern
     * @param g Graphics2D context
     */
    private void drawGrid(Graphics2D g) {
        g.setColor(new Color(255, 255, 255, 20));
        g.setStroke(new BasicStroke(1));
        
        // Vertical lines
        for (int x = 0; x < width; x += gridSize) {
            g.drawLine(x, 0, x, height);
        }
        
        // Horizontal lines
        for (int y = 0; y < height; y += gridSize) {
            g.drawLine(0, y, width, y);
        }
    }
    
    /**
     * Draws field decorations
     * @param g Graphics2D context
     */
    private void drawDecorations(Graphics2D g) {
        for (FieldDecoration decoration : decorations) {
            decoration.render(g);
        }
    }
    
    /**
     * Adds a decoration to the field
     * @param decoration FieldDecoration to add
     */
    public void addDecoration(FieldDecoration decoration) {
        decorations.add(decoration);
    }
    
    /**
     * Removes a decoration from the field
     * @param decoration FieldDecoration to remove
     */
    public void removeDecoration(FieldDecoration decoration) {
        decorations.remove(decoration);
    }
    
    /**
     * Clears all decorations
     */
    public void clearDecorations() {
        decorations.clear();
    }
    
    /**
     * Updates all decorations
     */
    public void updateDecorations() {
        decorations.removeIf(decoration -> !decoration.isActive());
        decorations.forEach(FieldDecoration::update);
    }
    
    /**
     * Gets field width
     * @return field width
     */
    public int getWidth() {
        return width;
    }
    
    /**
     * Gets field height
     * @return field height
     */
    public int getHeight() {
        return height;
    }
    
    /**
     * Gets center X coordinate
     * @return center X
     */
    public int getCenterX() {
        return centerX;
    }
    
    /**
     * Gets center Y coordinate
     * @return center Y
     */
    public int getCenterY() {
        return centerY;
    }
    
    /**
     * Gets left zone rectangle
     * @return left zone
     */
    public Rectangle getLeftZone() {
        return leftZone;
    }
    
    /**
     * Gets right zone rectangle
     * @return right zone
     */
    public Rectangle getRightZone() {
        return rightZone;
    }
    
    /**
     * Gets center zone rectangle
     * @return center zone
     */
    public Rectangle getCenterZone() {
        return centerZone;
    }
    
    /**
     * Sets background color
     * @param color New background color
     */
    public void setBackgroundColor(Color color) {
        this.backgroundColor = color;
    }
    
    /**
     * Sets center line visibility
     * @param visible Whether center line is visible
     */
    public void setCenterLineVisible(boolean visible) {
        this.showCenterLine = visible;
    }
    
    /**
     * Sets grid visibility
     * @param visible Whether grid is visible
     */
    public void setGridVisible(boolean visible) {
        this.showGrid = visible;
    }
    
    /**
     * Sets grid size
     * @param size Grid size in pixels
     */
    public void setGridSize(int size) {
        this.gridSize = size;
    }
    
    /**
     * Checks if a point is within field boundaries
     * @param x X coordinate
     * @param y Y coordinate
     * @return true if within boundaries
     */
    public boolean isWithinBounds(double x, double y) {
        return x >= 0 && x <= width && y >= 0 && y <= height;
    }
    
    /**
     * Gets field state for MQTT transmission
     * @return FieldState object
     */
    public FieldState getState() {
        return new FieldState(width, height, backgroundColor.getRGB(), showCenterLine, showGrid);
    }
    
    /**
     * Inner class for field decorations
     */
    public static class FieldDecoration {
        private double x, y;
        private Color color;
        private boolean active;
        private int lifeTime;
        private int maxLifeTime;
        private DecorationType type;
        
        public enum DecorationType {
            STAR, CONFETTI, FIREWORK, PARTICLE
        }
        
        public FieldDecoration(double x, double y, Color color, DecorationType type, int lifeTime) {
            this.x = x;
            this.y = y;
            this.color = color;
            this.type = type;
            this.maxLifeTime = lifeTime;
            this.lifeTime = lifeTime;
            this.active = true;
        }
        
        public void render(Graphics2D g) {
            if (!active) return;
            
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 
                               (int)(255 * (double)lifeTime / maxLifeTime)));
            
            switch (type) {
                case STAR:
                    drawStar(g, x, y, 10);
                    break;
                case CONFETTI:
                    g.fillOval((int)x, (int)y, 4, 4);
                    break;
                case FIREWORK:
                    drawFirework(g, x, y, 15);
                    break;
                case PARTICLE:
                    g.fillOval((int)x, (int)y, 2, 2);
                    break;
            }
        }
        
        public void update() {
            lifeTime--;
            if (lifeTime <= 0) {
                active = false;
            }
        }
        
        public boolean isActive() {
            return active;
        }
        
        private void drawStar(Graphics2D g, double x, double y, double size) {
            int[] xPoints = new int[10];
            int[] yPoints = new int[10];
            
            for (int i = 0; i < 10; i++) {
                double angle = i * Math.PI / 5;
                double radius = (i % 2 == 0) ? size : size / 2;
                xPoints[i] = (int)(x + radius * Math.cos(angle));
                yPoints[i] = (int)(y + radius * Math.sin(angle));
            }
            
            g.fillPolygon(xPoints, yPoints, 10);
        }
        
        private void drawFirework(Graphics2D g, double x, double y, double size) {
            for (int i = 0; i < 8; i++) {
                double angle = i * Math.PI / 4;
                double endX = x + size * Math.cos(angle);
                double endY = y + size * Math.sin(angle);
                g.drawLine((int)x, (int)y, (int)endX, (int)endY);
            }
        }
    }
    
    /**
     * Inner class for serializable field state
     */
    public static class FieldState implements java.io.Serializable {
        public int width, height;
        public int backgroundColorRGB;
        public boolean showCenterLine, showGrid;
        
        public FieldState(int width, int height, int backgroundColorRGB, boolean showCenterLine, boolean showGrid) {
            this.width = width;
            this.height = height;
            this.backgroundColorRGB = backgroundColorRGB;
            this.showCenterLine = showCenterLine;
            this.showGrid = showGrid;
        }
    }
}
