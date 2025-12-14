package assignment4;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * T5Fans - Audience reactions and visual effects class
 * 
 * Responsibilities:
 * - Manages fan reactions and visual effects
 * - Displays audience animations based on game events
 * - Handles crowd noise and celebration effects
 * - Provides dynamic visual feedback for exciting moments
 * 
 * Table: 5
 * Author: Luca Verweyen
 * 
 * @author @Lucalini
 * @version 1.0
 */
public class T5Fans {
    
    // Fan properties
    private List<Fan> fans;
    private int fieldWidth, fieldHeight;
    private Random random;
    
    // Reaction states
    private FanReaction currentReaction;
    private long reactionStartTime;
    private long reactionDuration;
    
    // Visual effects
    private List<VisualEffect> effects;
    private boolean showCrowdNoise;
    private boolean showCelebration;
    
    // Constants
    private static final int MAX_FANS = 8; // Reduced from 50
    private static final long REACTION_DURATION = 1000; // Reduced from 2 seconds
    
    /**
     * Enum for different fan reactions
     */
    public enum FanReaction {
        NEUTRAL, EXCITED, CELEBRATING, DISAPPOINTED, CHEERING
    }
    
    /**
     * Constructor for T5Fans
     * @param fieldWidth Width of the game field
     * @param fieldHeight Height of the game field
     */
    public T5Fans(int fieldWidth, int fieldHeight) {
        this.fieldWidth = fieldWidth;
        this.fieldHeight = fieldHeight;
        this.random = new Random();
        this.fans = new ArrayList<>();
        this.effects = new ArrayList<>();
        this.currentReaction = FanReaction.NEUTRAL;
        this.showCrowdNoise = true;
        this.showCelebration = true;
        
        initializeFans();
    }
    
    /**
     * Initializes fan positions and properties
     */
    private void initializeFans() {
        for (int i = 0; i < MAX_FANS; i++) {
            Fan fan = new Fan(
                random.nextInt(fieldWidth),
                random.nextInt(fieldHeight / 4) + fieldHeight * 3 / 4, // Bottom quarter
                random.nextFloat() * 0.5f + 0.5f, // Size between 0.5 and 1.0
                getRandomFanColor()
            );
            fans.add(fan);
        }
    }
    
    /**
     * Gets a random fan color
     * @return Random color
     */
    private Color getRandomFanColor() {
        Color[] colors = {
            new Color(255, 100, 100), // Red
            new Color(100, 255, 100), // Green
            new Color(100, 100, 255), // Blue
            new Color(255, 255, 100), // Yellow
            new Color(255, 100, 255), // Magenta
            new Color(100, 255, 255)  // Cyan
        };
        return colors[random.nextInt(colors.length)];
    }
    
    /**
     * Updates fan animations and effects
     */
    public void update() {
        long currentTime = System.currentTimeMillis();
        
        // Update fans
        for (Fan fan : fans) {
            fan.update(currentReaction);
        }
        
        // Update effects
        effects.removeIf(effect -> !effect.isActive());
        effects.forEach(VisualEffect::update);
        
        // Check if reaction should end
        if (currentTime - reactionStartTime > reactionDuration) {
            if (currentReaction != FanReaction.NEUTRAL) {
                setReaction(FanReaction.NEUTRAL);
            }
        }
    }
    
    /**
     * Renders all fans and effects
     * @param g Graphics2D context
     */
    public void render(Graphics2D g) {
        // Enable anti-aliasing
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Render fans
        for (Fan fan : fans) {
            fan.render(g);
        }
        
        // Render effects
        for (VisualEffect effect : effects) {
            effect.render(g);
        }
        
        // Render crowd noise indicator
        if (showCrowdNoise && currentReaction != FanReaction.NEUTRAL) {
            renderCrowdNoise(g);
        }
    }
    
    /**
     * Renders crowd noise visual indicator
     * @param g Graphics2D context
     */
    private void renderCrowdNoise(Graphics2D g) {
        g.setColor(new Color(255, 255, 0, 100));
        g.setFont(new Font("Arial", Font.BOLD, 16));
        
        String noiseText = getNoiseText();
        FontMetrics fm = g.getFontMetrics();
        int textWidth = fm.stringWidth(noiseText);
        int textHeight = fm.getHeight();
        
        // Draw background
        g.fillRoundRect(fieldWidth - textWidth - 20, 10, textWidth + 10, textHeight + 5, 5, 5);
        
        // Draw text
        g.setColor(Color.WHITE);
        g.drawString(noiseText, fieldWidth - textWidth - 15, 25);
    }
    
    /**
     * Gets noise text based on current reaction
     * @return Noise text
     */
    private String getNoiseText() {
        switch (currentReaction) {
            case EXCITED:
                return "WOO!";
            case CELEBRATING:
                return "YEAH!";
            case CHEERING:
                return "GO!";
            case DISAPPOINTED:
                return "AWW!";
            default:
                return "";
        }
    }
    
    /**
     * Sets fan reaction
     * @param reaction New reaction
     */
    public void setReaction(FanReaction reaction) {
        this.currentReaction = reaction;
        this.reactionStartTime = System.currentTimeMillis();
        this.reactionDuration = REACTION_DURATION;
        
        // Add visual effects based on reaction
        addReactionEffects(reaction);
    }
    
    /**
     * Adds visual effects for a reaction
     * @param reaction Fan reaction
     */
    private void addReactionEffects(FanReaction reaction) {
        switch (reaction) {
            case EXCITED:
                addConfettiEffect();
                break;
            case CELEBRATING:
                addFireworkEffect();
                addConfettiEffect();
                break;
            case CHEERING:
                addWaveEffect();
                break;
            case DISAPPOINTED:
                addDisappointmentEffect();
                break;
        }
    }
    
    /**
     * Adds confetti effect
     */
    private void addConfettiEffect() {
        for (int i = 0; i < 5; i++) { // Reduced from 20
            VisualEffect effect = new ConfettiEffect(
                random.nextInt(fieldWidth),
                random.nextInt(fieldHeight / 2),
                getRandomFanColor(),
                1000 // Reduced duration
            );
            effects.add(effect);
        }
    }
    
    /**
     * Adds firework effect
     */
    private void addFireworkEffect() {
        for (int i = 0; i < 2; i++) { // Reduced from 5
            VisualEffect effect = new FireworkEffect(
                random.nextInt(fieldWidth),
                random.nextInt(fieldHeight / 3),
                getRandomFanColor(),
                1500 // Reduced duration
            );
            effects.add(effect);
        }
    }
    
    /**
     * Adds wave effect
     */
    private void addWaveEffect() {
        VisualEffect effect = new WaveEffect(
            fieldWidth / 2,
            fieldHeight * 3 / 4,
            Color.YELLOW,
            1500
        );
        effects.add(effect);
    }
    
    /**
     * Adds disappointment effect
     */
    private void addDisappointmentEffect() {
        VisualEffect effect = new DisappointmentEffect(
            fieldWidth / 2,
            fieldHeight * 3 / 4,
            Color.GRAY,
            1000
        );
        effects.add(effect);
    }
    
    /**
     * Triggers score celebration
     * @param playerNumber Player who scored (1 or 2)
     */
    public void triggerScoreCelebration(int playerNumber) {
        setReaction(FanReaction.CELEBRATING);
        
        // Add special celebration effects
        if (showCelebration) {
            addScoreCelebrationEffects(playerNumber);
        }
    }
    
    /**
     * Adds score celebration effects
     * @param playerNumber Player who scored
     */
    private void addScoreCelebrationEffects(int playerNumber) {
        // Add player-specific effects
        Color playerColor = (playerNumber == 1) ? Color.BLUE : Color.RED;
        
        for (int i = 0; i < 10; i++) {
            VisualEffect effect = new ScoreEffect(
                random.nextInt(fieldWidth),
                random.nextInt(fieldHeight / 2),
                playerColor,
                3000
            );
            effects.add(effect);
        }
    }
    
    /**
     * Triggers exciting moment
     */
    public void triggerExcitingMoment() {
        setReaction(FanReaction.EXCITED);
    }
    
    /**
     * Triggers cheering
     */
    public void triggerCheering() {
        setReaction(FanReaction.CHEERING);
    }
    
    /**
     * Sets crowd noise visibility
     * @param visible Whether crowd noise is visible
     */
    public void setCrowdNoiseVisible(boolean visible) {
        this.showCrowdNoise = visible;
    }
    
    /**
     * Sets celebration visibility
     * @param visible Whether celebrations are visible
     */
    public void setCelebrationVisible(boolean visible) {
        this.showCelebration = visible;
    }
    
    /**
     * Gets current fan reaction
     * @return Current reaction
     */
    public FanReaction getCurrentReaction() {
        return currentReaction;
    }
    
    /**
     * Inner class for individual fan
     */
    private static class Fan {
        private double x, y;
        private float size;
        private Color color;
        private double animationTime;
        private double bounceHeight;
        
        public Fan(double x, double y, float size, Color color) {
            this.x = x;
            this.y = y;
            this.size = size;
            this.color = color;
            this.animationTime = 0;
            this.bounceHeight = 0;
        }
        
        public void update(FanReaction reaction) {
            animationTime += 0.1;
            
        switch (reaction) {
            case EXCITED:
            case CELEBRATING:
            case CHEERING:
                bounceHeight = Math.sin(animationTime * 3) * 5;
                break;
            case DISAPPOINTED:
                bounceHeight = Math.sin(animationTime * 0.5) * 2;
                break;
            case NEUTRAL:
            default:
                bounceHeight = Math.sin(animationTime * 0.2) * 1;
                break;
        }
        }
        
        public void render(Graphics2D g) {
            g.setColor(color);
            
            // Draw fan body
            int fanSize = (int)(10 * size);
            g.fillOval((int)x - fanSize/2, (int)(y + bounceHeight) - fanSize/2, fanSize, fanSize);
            
            // Draw fan arms (waving)
            if (bounceHeight > 0) {
                g.setStroke(new BasicStroke(2));
                g.drawLine((int)x - fanSize/2, (int)(y + bounceHeight), 
                          (int)x - fanSize, (int)(y + bounceHeight - 5));
                g.drawLine((int)x + fanSize/2, (int)(y + bounceHeight), 
                          (int)x + fanSize, (int)(y + bounceHeight - 5));
            }
        }
    }
    
    /**
     * Abstract class for visual effects
     */
    private static abstract class VisualEffect {
        protected double x, y;
        protected Color color;
        protected long lifeTime;
        protected long maxLifeTime;
        protected boolean active;
        
        public VisualEffect(double x, double y, Color color, long lifeTime) {
            this.x = x;
            this.y = y;
            this.color = color;
            this.maxLifeTime = lifeTime;
            this.lifeTime = lifeTime;
            this.active = true;
        }
        
        public abstract void render(Graphics2D g);
        
        public void update() {
            lifeTime -= 16; // Assuming 60 FPS
            if (lifeTime <= 0) {
                active = false;
            }
        }
        
        public boolean isActive() {
            return active;
        }
    }
    
    /**
     * Confetti effect class
     */
    private static class ConfettiEffect extends VisualEffect {
        private double velocityX, velocityY;
        private double rotation;
        
        public ConfettiEffect(double x, double y, Color color, long lifeTime) {
            super(x, y, color, lifeTime);
            this.velocityX = (Math.random() - 0.5) * 4;
            this.velocityY = -Math.random() * 3 - 1;
            this.rotation = 0;
        }
        
        @Override
        public void render(Graphics2D g) {
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 
                               (int)(255 * lifeTime / maxLifeTime)));
            
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.translate(x, y);
            g2d.rotate(rotation);
            g2d.fillRect(-2, -2, 4, 4);
            g2d.dispose();
        }
        
        @Override
        public void update() {
            super.update();
            x += velocityX;
            y += velocityY;
            velocityY += 0.1; // Gravity
            rotation += 0.1;
        }
    }
    
    /**
     * Firework effect class
     */
    private static class FireworkEffect extends VisualEffect {
        private List<FireworkParticle> particles;
        
        public FireworkEffect(double x, double y, Color color, long lifeTime) {
            super(x, y, color, lifeTime);
            this.particles = new ArrayList<>();
            
            // Create firework particles
            for (int i = 0; i < 12; i++) {
                double angle = i * Math.PI * 2 / 12;
                double speed = Math.random() * 3 + 2;
                particles.add(new FireworkParticle(
                    x, y,
                    Math.cos(angle) * speed,
                    Math.sin(angle) * speed,
                    color
                ));
            }
        }
        
        @Override
        public void render(Graphics2D g) {
            for (FireworkParticle particle : particles) {
                particle.render(g);
            }
        }
        
        @Override
        public void update() {
            super.update();
            particles.forEach(FireworkParticle::update);
            particles.removeIf(p -> !p.isActive());
        }
    }
    
    /**
     * Wave effect class
     */
    private static class WaveEffect extends VisualEffect {
        private double waveRadius;
        
        public WaveEffect(double x, double y, Color color, long lifeTime) {
            super(x, y, color, lifeTime);
            this.waveRadius = 0;
        }
        
        @Override
        public void render(Graphics2D g) {
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 
                               (int)(100 * lifeTime / maxLifeTime)));
            g.setStroke(new BasicStroke(3));
            g.drawOval((int)(x - waveRadius), (int)(y - waveRadius), 
                      (int)(waveRadius * 2), (int)(waveRadius * 2));
        }
        
        @Override
        public void update() {
            super.update();
            waveRadius += 2;
        }
    }
    
    /**
     * Disappointment effect class
     */
    private static class DisappointmentEffect extends VisualEffect {
        private double dropY;
        
        public DisappointmentEffect(double x, double y, Color color, long lifeTime) {
            super(x, y, color, lifeTime);
            this.dropY = 0;
        }
        
        @Override
        public void render(Graphics2D g) {
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 
                               (int)(150 * lifeTime / maxLifeTime)));
            g.setStroke(new BasicStroke(2));
            g.drawLine((int)x, (int)y, (int)x, (int)(y + dropY));
        }
        
        @Override
        public void update() {
            super.update();
            dropY += 1;
        }
    }
    
    /**
     * Score effect class
     */
    private static class ScoreEffect extends VisualEffect {
        private double scale;
        
        public ScoreEffect(double x, double y, Color color, long lifeTime) {
            super(x, y, color, lifeTime);
            this.scale = 0;
        }
        
        @Override
        public void render(Graphics2D g) {
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 
                               (int)(200 * lifeTime / maxLifeTime)));
            g.setFont(new Font("Arial", Font.BOLD, (int)(20 * scale)));
            FontMetrics fm = g.getFontMetrics();
            String text = "GOAL!";
            g.drawString(text, (int)(x - fm.stringWidth(text) / 2), (int)(y + fm.getHeight() / 2));
        }
        
        @Override
        public void update() {
            super.update();
            scale = Math.min(1.0, scale + 0.05);
        }
    }
    
    /**
     * Firework particle class
     */
    private static class FireworkParticle {
        private double x, y, velocityX, velocityY;
        private Color color;
        private boolean active;
        
        public FireworkParticle(double x, double y, double velocityX, double velocityY, Color color) {
            this.x = x;
            this.y = y;
            this.velocityX = velocityX;
            this.velocityY = velocityY;
            this.color = color;
            this.active = true;
        }
        
        public void render(Graphics2D g) {
            g.setColor(color);
            g.fillOval((int)x - 2, (int)y - 2, 4, 4);
        }
        
        public void update() {
            x += velocityX;
            y += velocityY;
            velocityY += 0.05; // Gravity
            
            if (y > 600) { // Assuming field height
                active = false;
            }
        }
        
        public boolean isActive() {
            return active;
        }
    }
}
