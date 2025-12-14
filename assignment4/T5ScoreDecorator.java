package assignment4;

import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * T5ScoreDecorator - Dynamic visual decorations based on score class
 * 
 * Responsibilities:
 * - Manages score-based visual effects and decorations
 * - Triggers animations for scoring events and milestones
 * - Provides creative visual feedback for game achievements
 * - Manages decoration lifecycle and cleanup
 * - Creates engaging visual experiences for players
 * 
 * Table: 5
 * Author: Luca Verweyen
 * 
 * @author @Lucalini
 * @version 1.0
 */
public class T5ScoreDecorator {
    
    // Decoration storage
    private List<ScoreDecoration> decorations;
    private int maxDecorations;
    
    // Score milestones
    private Set<Integer> scoreMilestones;
    private Map<Integer, DecorationType> milestoneDecorations;
    
    // Visual properties
    private Random random;
    private Color[] celebrationColors;
    
    // Constants
    private static final int DEFAULT_MAX_DECORATIONS = 20; // Reduced from 100
    private static final int[] DEFAULT_MILESTONES = {3, 5}; // Reduced milestones
    
    /**
     * Enum for decoration types
     */
    public enum DecorationType {
        EMOJI, STAR, CONFETTI, FIREWORK, TROPHY, BANNER, PARTICLE, SPARKLE
    }
    
    /**
     * Constructor for T5ScoreDecorator
     */
    public T5ScoreDecorator() {
        this.decorations = new ArrayList<>();
        this.maxDecorations = DEFAULT_MAX_DECORATIONS;
        this.random = new Random();
        this.scoreMilestones = new HashSet<>();
        this.milestoneDecorations = new HashMap<>();
        
        // Initialize celebration colors
        this.celebrationColors = new Color[]{
            Color.YELLOW, Color.ORANGE, Color.PINK, Color.CYAN,
            Color.MAGENTA, Color.GREEN, Color.BLUE, Color.RED
        };
        
        // Initialize score milestones
        initializeMilestones();
    }
    
    /**
     * Initializes score milestones and their decorations
     */
    private void initializeMilestones() {
        for (int milestone : DEFAULT_MILESTONES) {
            scoreMilestones.add(milestone);
        }
        
        // Assign decorations to milestones (removed emojis)
        milestoneDecorations.put(3, DecorationType.STAR);
        milestoneDecorations.put(5, DecorationType.CONFETTI);
    }
    
    /**
     * Updates all decorations
     */
    public void update() {
        // Remove expired decorations
        decorations.removeIf(decoration -> !decoration.isActive());
        
        // Update active decorations
        decorations.forEach(ScoreDecoration::update);
    }
    
    /**
     * Renders all decorations
     * @param g Graphics2D context
     */
    public void render(Graphics2D g) {
        if (decorations.isEmpty()) return;
        
        // Enable anti-aliasing
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Render decorations
        for (ScoreDecoration decoration : decorations) {
            decoration.render(g);
        }
    }
    
    /**
     * Adds a score effect when a player scores
     * @param player Player who scored (1 or 2)
     * @param player1Score Player 1 current score
     * @param player2Score Player 2 current score
     */
    public void addScoreEffect(int player, int player1Score, int player2Score) {
        int score = (player == 1) ? player1Score : player2Score;
        
        // Check for milestone achievements
        if (scoreMilestones.contains(score)) {
            addMilestoneDecoration(player, score);
        }
        
        // Add general score celebration
        addScoreCelebration(player, score);
    }
    
    /**
     * Adds a milestone decoration
     * @param player Player who achieved milestone
     * @param score Score that triggered milestone
     */
    private void addMilestoneDecoration(int player, int score) {
        DecorationType type = milestoneDecorations.get(score);
        if (type == null) return;
        
        Color playerColor = (player == 1) ? Color.BLUE : Color.RED;
        
        switch (type) {
            case STAR:
                addStarDecoration(player, playerColor);
                break;
            case CONFETTI:
                addConfettiDecoration(player, playerColor);
                break;
            case FIREWORK:
                addFireworkDecoration(player, playerColor);
                break;
            case TROPHY:
                addTrophyDecoration(player);
                break;
            case BANNER:
                addBannerDecoration(player);
                break;
            case PARTICLE:
                addScoreParticles(player);
                break;
            case SPARKLE:
                addScoreParticles(player);
                break;
            case EMOJI:
            default:
                // Emojis removed - no action
                break;
        }
    }
    
    /**
     * Adds score celebration decorations
     * @param player Player who scored
     * @param score Current score
     */
    private void addScoreCelebration(int player, int score) {
        // Add basic score celebration
        addScoreParticles(player);
        
        // Add score-specific effects
        if (score >= 5) {
            addTrophyDecoration(player);
        }
        if (score >= 10) {
            addBannerDecoration(player);
        }
    }
    
    /**
     * Adds emoji decorations
     * @param player Player number
     * @param color Player color
     */
    private void addEmojiDecoration(int player, Color color) {
        String[] emojis = {"😊", "🎉", "👍", "🔥", "⚡", "💫"};
        String emoji = emojis[random.nextInt(emojis.length)];
        
        int x = (player == 1) ? 100 : 700;
        int y = 200 + random.nextInt(200);
        
        ScoreDecoration decoration = new EmojiDecoration(x, y, emoji, color, 3000);
        decorations.add(decoration);
    }
    
    /**
     * Adds star decorations
     * @param player Player number
     * @param color Player color
     */
    private void addStarDecoration(int player, Color color) {
        for (int i = 0; i < 5; i++) {
            int x = (player == 1) ? 50 + random.nextInt(200) : 550 + random.nextInt(200);
            int y = 100 + random.nextInt(400);
            
            ScoreDecoration decoration = new StarDecoration(x, y, color, 2000);
            decorations.add(decoration);
        }
    }
    
    /**
     * Adds confetti decorations
     * @param player Player number
     * @param color Player color
     */
    private void addConfettiDecoration(int player, Color color) {
        for (int i = 0; i < 5; i++) { // Reduced from 20
            int x = (player == 1) ? 50 + random.nextInt(300) : 450 + random.nextInt(300);
            int y = 100 + random.nextInt(200);
            
            Color confettiColor = celebrationColors[random.nextInt(celebrationColors.length)];
            ScoreDecoration decoration = new ConfettiDecoration(x, y, confettiColor, 1200); // Reduced duration
            decorations.add(decoration);
        }
    }
    
    /**
     * Adds firework decorations
     * @param player Player number
     * @param color Player color
     */
    private void addFireworkDecoration(int player, Color color) {
        for (int i = 0; i < 1; i++) { // Reduced from 3
            int x = (player == 1) ? 100 + random.nextInt(200) : 500 + random.nextInt(200);
            int y = 150 + random.nextInt(300);
            
            ScoreDecoration decoration = new FireworkDecoration(x, y, color, 2000); // Reduced duration
            decorations.add(decoration);
        }
    }
    
    /**
     * Adds score particles
     * @param player Player number
     */
    private void addScoreParticles(int player) {
        for (int i = 0; i < 3; i++) { // Reduced from 10
            int x = (player == 1) ? 100 + random.nextInt(200) : 500 + random.nextInt(200);
            int y = 200 + random.nextInt(200);
            
            Color particleColor = celebrationColors[random.nextInt(celebrationColors.length)];
            ScoreDecoration decoration = new ParticleDecoration(x, y, particleColor, 800); // Reduced duration
            decorations.add(decoration);
        }
    }
    
    /**
     * Adds trophy decoration
     * @param player Player number
     */
    private void addTrophyDecoration(int player) {
        int x = (player == 1) ? 150 : 650;
        int y = 100;
        
        Color trophyColor = new Color(255, 215, 0); // Gold color
        ScoreDecoration decoration = new TrophyDecoration(x, y, trophyColor, 5000);
        decorations.add(decoration);
    }
    
    /**
     * Adds banner decoration
     * @param player Player number
     */
    private void addBannerDecoration(int player) {
        int x = (player == 1) ? 50 : 550;
        int y = 50;
        
        Color bannerColor = (player == 1) ? Color.BLUE : Color.RED;
        ScoreDecoration decoration = new BannerDecoration(x, y, "AMAZING!", bannerColor, 6000);
        decorations.add(decoration);
    }
    
    /**
     * Adds paddle hit effect
     * @param x Paddle x position
     * @param y Paddle y position
     */
    public void addPaddleHitEffect(double x, double y) {
        for (int i = 0; i < 5; i++) {
            int particleX = (int)x + random.nextInt(20) - 10;
            int particleY = (int)y + random.nextInt(20) - 10;
            
            Color particleColor = celebrationColors[random.nextInt(celebrationColors.length)];
            ScoreDecoration decoration = new SparkleDecoration(particleX, particleY, particleColor, 800);
            decorations.add(decoration);
        }
    }
    
    /**
     * Adds game end effect
     * @param winner Winner player number
     */
    public void addGameEndEffect(int winner) {
        // Add victory celebration
        Color winnerColor = (winner == 1) ? Color.BLUE : Color.RED;
        
        // Add multiple celebration effects
        addConfettiDecoration(winner, winnerColor);
        addFireworkDecoration(winner, winnerColor);
        addBannerDecoration(winner);
        addTrophyDecoration(winner);
        
        // Add victory text
        int x = 400;
        int y = 300;
        ScoreDecoration decoration = new VictoryTextDecoration(x, y, "VICTORY!", winnerColor, 10000);
        decorations.add(decoration);
    }
    
    /**
     * Clears all decorations
     */
    public void clearDecorations() {
        decorations.clear();
    }
    
    /**
     * Adds a custom decoration
     * @param decoration Decoration to add
     */
    public void addDecoration(ScoreDecoration decoration) {
        if (decorations.size() < maxDecorations) {
            decorations.add(decoration);
        }
    }
    
    /**
     * Sets maximum number of decorations
     * @param maxDecorations Maximum number of decorations
     */
    public void setMaxDecorations(int maxDecorations) {
        this.maxDecorations = maxDecorations;
    }
    
    /**
     * Gets current decoration count
     * @return Number of active decorations
     */
    public int getDecorationCount() {
        return decorations.size();
    }
    
    /**
     * Abstract base class for score decorations
     */
    public static abstract class ScoreDecoration {
        protected double x, y;
        protected Color color;
        protected long lifeTime;
        protected long maxLifeTime;
        protected boolean active;
        protected double scale;
        protected double rotation;
        
        public ScoreDecoration(double x, double y, Color color, long lifeTime) {
            this.x = x;
            this.y = y;
            this.color = color;
            this.maxLifeTime = lifeTime;
            this.lifeTime = lifeTime;
            this.active = true;
            this.scale = 1.0;
            this.rotation = 0.0;
        }
        
        public abstract void render(Graphics2D g);
        
        public void update() {
            lifeTime -= 16; // Assuming 60 FPS
            if (lifeTime <= 0) {
                active = false;
            }
            
            // Update scale and rotation for animation
            updateAnimation();
        }
        
        protected void updateAnimation() {
            // Override in subclasses for specific animations
        }
        
        public boolean isActive() {
            return active;
        }
        
        public double getAlpha() {
            return (double) lifeTime / maxLifeTime;
        }
    }
    
    /**
     * Emoji decoration class
     */
    private static class EmojiDecoration extends ScoreDecoration {
        private String emoji;
        
        public EmojiDecoration(double x, double y, String emoji, Color color, long lifeTime) {
            super(x, y, color, lifeTime);
            this.emoji = emoji;
        }
        
        @Override
        public void render(Graphics2D g) {
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 
                               (int)(255 * getAlpha())));
            g.setFont(new Font("Arial", Font.BOLD, (int)(24 * scale)));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(emoji, (int)(x - fm.stringWidth(emoji) / 2), (int)(y + fm.getHeight() / 2));
        }
        
        @Override
        protected void updateAnimation() {
            scale = 1.0 + Math.sin((maxLifeTime - lifeTime) * 0.01) * 0.3;
        }
    }
    
    /**
     * Star decoration class
     */
    private static class StarDecoration extends ScoreDecoration {
        public StarDecoration(double x, double y, Color color, long lifeTime) {
            super(x, y, color, lifeTime);
        }
        
        @Override
        public void render(Graphics2D g) {
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 
                               (int)(255 * getAlpha())));
            
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.translate(x, y);
            g2d.rotate(rotation);
            g2d.scale(scale, scale);
            
            drawStar(g2d, 0, 0, 15);
            g2d.dispose();
        }
        
        @Override
        protected void updateAnimation() {
            rotation += 0.1;
            scale = 1.0 + Math.sin((maxLifeTime - lifeTime) * 0.005) * 0.5;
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
    }
    
    /**
     * Confetti decoration class
     */
    private static class ConfettiDecoration extends ScoreDecoration {
        private double velocityX, velocityY;
        
        public ConfettiDecoration(double x, double y, Color color, long lifeTime) {
            super(x, y, color, lifeTime);
            this.velocityX = (Math.random() - 0.5) * 4;
            this.velocityY = -Math.random() * 3 - 1;
        }
        
        @Override
        public void render(Graphics2D g) {
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 
                               (int)(255 * getAlpha())));
            g.fillRect((int)x - 2, (int)y - 2, 4, 4);
        }
        
        @Override
        protected void updateAnimation() {
            x += velocityX;
            y += velocityY;
            velocityY += 0.1; // Gravity
            rotation += 0.1;
        }
    }
    
    /**
     * Firework decoration class
     */
    private static class FireworkDecoration extends ScoreDecoration {
        private List<FireworkParticle> particles;
        
        public FireworkDecoration(double x, double y, Color color, long lifeTime) {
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
     * Trophy decoration class
     */
    private static class TrophyDecoration extends ScoreDecoration {
        public TrophyDecoration(double x, double y, Color color, long lifeTime) {
            super(x, y, color, lifeTime);
        }
        
        @Override
        public void render(Graphics2D g) {
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 
                               (int)(255 * getAlpha())));
            
            // Draw trophy
            g.fillRect((int)x - 10, (int)y - 20, 20, 15);
            g.fillRect((int)x - 5, (int)y - 25, 10, 5);
            g.fillOval((int)x - 15, (int)y - 5, 30, 10);
        }
        
        @Override
        protected void updateAnimation() {
            scale = 1.0 + Math.sin((maxLifeTime - lifeTime) * 0.01) * 0.2;
        }
    }
    
    /**
     * Banner decoration class
     */
    private static class BannerDecoration extends ScoreDecoration {
        private String text;
        
        public BannerDecoration(double x, double y, String text, Color color, long lifeTime) {
            super(x, y, color, lifeTime);
            this.text = text;
        }
        
        @Override
        public void render(Graphics2D g) {
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 
                               (int)(255 * getAlpha())));
            g.setFont(new Font("Arial", Font.BOLD, (int)(20 * scale)));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(text, (int)(x - fm.stringWidth(text) / 2), (int)(y + fm.getHeight() / 2));
        }
        
        @Override
        protected void updateAnimation() {
            scale = 1.0 + Math.sin((maxLifeTime - lifeTime) * 0.005) * 0.3;
        }
    }
    
    /**
     * Particle decoration class
     */
    private static class ParticleDecoration extends ScoreDecoration {
        private double velocityX, velocityY;
        
        public ParticleDecoration(double x, double y, Color color, long lifeTime) {
            super(x, y, color, lifeTime);
            this.velocityX = (Math.random() - 0.5) * 2;
            this.velocityY = (Math.random() - 0.5) * 2;
        }
        
        @Override
        public void render(Graphics2D g) {
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 
                               (int)(255 * getAlpha())));
            g.fillOval((int)x - 1, (int)y - 1, 2, 2);
        }
        
        @Override
        protected void updateAnimation() {
            x += velocityX;
            y += velocityY;
            velocityX *= 0.98; // Friction
            velocityY *= 0.98;
        }
    }
    
    /**
     * Sparkle decoration class
     */
    private static class SparkleDecoration extends ScoreDecoration {
        public SparkleDecoration(double x, double y, Color color, long lifeTime) {
            super(x, y, color, lifeTime);
        }
        
        @Override
        public void render(Graphics2D g) {
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 
                               (int)(255 * getAlpha())));
            
            // Draw sparkle
            g.drawLine((int)x - 3, (int)y, (int)x + 3, (int)y);
            g.drawLine((int)x, (int)y - 3, (int)x, (int)y + 3);
            g.drawLine((int)x - 2, (int)y - 2, (int)x + 2, (int)y + 2);
            g.drawLine((int)x - 2, (int)y + 2, (int)x + 2, (int)y - 2);
        }
        
        @Override
        protected void updateAnimation() {
            scale = 1.0 + Math.sin((maxLifeTime - lifeTime) * 0.02) * 0.5;
        }
    }
    
    /**
     * Victory text decoration class
     */
    private static class VictoryTextDecoration extends ScoreDecoration {
        private String text;
        
        public VictoryTextDecoration(double x, double y, String text, Color color, long lifeTime) {
            super(x, y, color, lifeTime);
            this.text = text;
        }
        
        @Override
        public void render(Graphics2D g) {
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 
                               (int)(255 * getAlpha())));
            g.setFont(new Font("Arial", Font.BOLD, (int)(36 * scale)));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(text, (int)(x - fm.stringWidth(text) / 2), (int)(y + fm.getHeight() / 2));
        }
        
        @Override
        protected void updateAnimation() {
            scale = 1.0 + Math.sin((maxLifeTime - lifeTime) * 0.003) * 0.4;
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
