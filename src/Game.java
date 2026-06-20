import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.AlphaComposite;
import java.util.ArrayList;
import java.util.Iterator;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import game2D.*;
//STUDENT ID: 3144423
@SuppressWarnings("serial")
public class Game extends GameCore implements MouseListener, MouseMotionListener {    
    static int screenWidth = 512;   // Screen width in pixels
    static int screenHeight = 384;  // Screen height in pixels

    // Physics constants for player movement
    float gravity = 0.0015f;        // Gravity strength affecting player fall
    float jumpVelocity = -0.6f;     // Initial upward velocity for jumps
    float moveSpeed = 0.2f;         // Horizontal movement speed

    // Player state flags
    boolean jumping = false;        // True if player is currently jumping
    boolean moveLeft = false;       // True if player is moving left
    boolean moveRight = false;      // True if player is moving right
    boolean shielding = false;      // True if player is using shield
    boolean attacking = false;      // True if player is attacking
    boolean canDoubleJump = true;   // True if player can perform a double jump
    boolean doubleJumping = false;  // True if player is in double jump state
    boolean debug = false;          // Toggle for debug mode (e.g., bounding boxes)
    boolean isDead = false;         // True if player has died
    boolean showDeathMessage = false; // True to display death message
    boolean facingRight = true;     // Direction player is facing (right = true)
    long deathMessageTimer = 0;     // Timer for displaying death message
    final long DEATH_MESSAGE_DURATION = 7000; // Duration (ms) to show death message
    
    // UI elements
    private Sprite muteButton;      // Sprite for mute/unmute button
    private Rectangle muteButtonRect; // Clickable area for mute button
    private Sprite pauseButton;     // Sprite for pause button
    private Rectangle pauseButtonRect; // Clickable area for pause button
    private boolean isMuted = false; // True if game sound is muted
    
    // Damage and health-related variables
    private long lastDamageTime = 0;   // Timestamp of last damage taken
    private final long DAMAGE_DELAY = 1500; // Cooldown (ms) between damage events
    private long heartFadeTimer = 0;   // Timer for fading out a heart
    private final long HEART_FADE_DURATION = 500; // Duration (ms) for heart fade
    private boolean fadingHeart = false; // True if a heart is currently fading
    private int fadingHeartIndex = -1;   // Index of fading heart in lifeSprites
    private String lastDamageCause = "unknown"; // Tracks cause of last damage
    
    // Game progress variables
    private Rectangle[] titleOptionRects; // Clickable areas for title menu options
    private Rectangle[] pauseOptionRects; // Clickable areas for pause menu options
    private int coinsCollected = 0;       // Number of coins collected
    private long gameTimeLimit = 150000;  // Total time limit for game (ms)
    private long gameStartTime = 0;       // Timestamp when game started
    private long remainingTime = 0;       // Remaining time in game (ms)
    private Animation coinIconAnim;       // Animation for coin icon in HUD
    private Sprite coinIcon;              // Sprite for coin icon in HUD
    private boolean gameCompleted = false; // True if game is fully completed
    private boolean timeExpired = false;  // True if time limit is reached
    private boolean goalReached = false;  // True if coin goal is achieved
    private final int GOAL_COINS = 50;    // Number of coins needed to win

    // Enemy and level tracking
    private int totalEnemies = 0;         // Total enemies in current level
    private int enemiesDefeated = 0;      // Number of enemies defeated
    private int currentLevel = 1;         // Current level (1 or 2)
    private boolean levelCompleted = false; // True if current level is completed
    private ArrayList<Enemy> enemies = new ArrayList<>(); // List of active enemies

    // Game states for managing different screens
    enum GameState {
        TITLE_SCREEN,   // Main menu screen
        PLAYING,        // Active gameplay
        PAUSED,         // Game paused
        GAME_OVER,      // Game over screen
        HOW_TO_PLAY,    // Instructions screen
        LEVEL_COMPLETE  // Level completion dialog
    }
    
    // UI styling variables
    private Sprite titleBackground;  // Background image for title screen
    private Color menuBackgroundColor = new Color(0, 0, 0, 100);  // Semi-transparent black for menus
    private Color selectedColor = new Color(0, 191, 255);         // Blue for selected menu items
    private Color unselectedColor = new Color(240, 240, 240);     // Off-white for unselected items
    private Color hoverColor = new Color(65, 105, 225, 180);      // Hover effect color
    private Font titleFont = new Font("Arial", Font.BOLD, 48);    // Font for titles
    private Font menuFont = new Font("Arial", Font.PLAIN, 28);    // Font for menu options
    private Font smallFont = new Font("Arial", Font.PLAIN, 16);   // Font for small text
    GameState currentState = GameState.TITLE_SCREEN;              // Current game state

    private Sound backgroundMusic;
    private boolean musicInitialized = false;
    private final String LEVEL1_MUSIC = "music/Magic.mid";
    private final String LEVEL2_MUSIC = "music/Dragon.midi";
    private final String TITLE_MUSIC = "music/Dragon.midi";
    
    // Menu options and selection tracking
    int titleSelection = 0;         // Currently selected title menu option
    int pauseSelection = 0;         // Currently selected pause menu option
    String[] titleOptions = { "Start Game", "How to Play", "Quit" }; // Title menu options
    String[] pauseOptions = { "Resume", "Restart", "Quit to Title" }; // Pause menu options

    // Timers for actions
    long attackTimer = 0;           // Timer for attack duration
    long shieldTimer = 0;           // Timer for shield duration
    final long ATTACK_DURATION = 500; // Duration (ms) of attack animation
    final long SHIELD_DURATION = 1000; // Duration (ms) of shield animation

    // Player animations
    Animation idleAnim;             // Animation for idle state
    Animation walkAnim;             // Animation for walking
    Animation jumpAnim;             // Animation for jumping
    Animation attackAnim;           // Animation for attacking
    Animation shieldAnim;           // Animation for shielding
    Animation heartAnim;            // Animation for life hearts

    String currentAnimState = "idle"; // Current animation state of player
    Sprite player = null;             // Player sprite object

    // Parallax background layers for levels
    private Sprite[] level1BackgroundLayers = new Sprite[4]; // Background layers for Level 1
    private Sprite[] level2BackgroundLayers = new Sprite[4]; // Background layers for Level 2
    private float[] parallaxSpeeds = { 0.05f, 0.1f, 0.3f, 0.5f }; // Speeds for parallax effect

    ArrayList<Tile> collidedTiles = new ArrayList<Tile>(); // List of tiles player is colliding with

    TileMap tmap = new TileMap();     // Tile map for the game level
    private char[][] originalMapData; // Stores original map data for resetting

    long total;                       // Total elapsed time for scoring
    boolean grounded = false;         // True if player is on the ground

    private int lives = 3;            // Number of player lives
    private ArrayList<Sprite> lifeSprites = new ArrayList<>(); // Sprites for displaying lives

    // Main method to launch the game
    public static void main(String[] args) {
        Game gct = new Game();
        gct.init();                   // Initialize game components
        gct.run(false, screenWidth, screenHeight); // Start game loop
    }

    // Initialize game resources and setup
    public void init() {
        Sprite s;

        tmap.loadMap("maps", "map.txt"); // Load initial map from file
        saveOriginalMapState();          // Save map state for resets
        setSize(tmap.getPixelWidth() / 3, tmap.getPixelHeight()); // Set window size
        setVisible(true);

        initParallaxBackgrounds();       // Setup background layers
        initPlayerAnimations();          // Load player animations

        player = new Sprite(idleAnim);   // Create player sprite with idle animation

        // Setup title screen background
        Animation titleAnim = new Animation();
        titleAnim.addFrame(loadImage("images/Title_screen11.png"), 1000);
        titleBackground = new Sprite(titleAnim);
        titleBackground.setPosition(0, 0);
        titleBackground.show();

        // Add mouse listeners for UI interaction
        addMouseListener(this);
        addMouseMotionListener(this);

        // Setup pause button
        Animation pauseAnim = new Animation();
        pauseAnim.addFrame(loadImage("images/pause.png"), 1000);
        pauseButton = new Sprite(pauseAnim);
        pauseButton.setPosition(getWidth() - 60, 10);
        pauseButton.show();
        pauseButtonRect = new Rectangle(getWidth() - 60, 10, 50, 50);

        // Setup mute button with two frames (muted/unmuted)
        Animation muteAnim = new Animation();
        muteAnim.addFrame(loadImage("images/mute.png"), 1000);    // Muted state
        muteAnim.addFrame(loadImage("images/unmute.png"), 1000);  // Unmuted state
        muteButton = new Sprite(muteAnim);
        muteButton.setPosition(getWidth() - 110, 10);
        muteButton.show();
        muteButtonRect = new Rectangle(getWidth() - 110, 10, 50, 50);
        
        // Set initial mute state
        muteButton.setAnimationFrame(isMuted ? 0 : 1);
        Sound.setMuted(isMuted);
    
        initialiseGame();                // Setup initial game state
        currentState = GameState.TITLE_SCREEN; // Start at title screen
        playBackgroundMusic(TITLE_MUSIC);
    }

    // Initialize score and timer for a new game
    private void initScoreAndTimer() {
        coinIconAnim = new Animation();
        coinIconAnim.addFrame(loadImage("images/coin_2.png"), 1000);
        coinIcon = new Sprite(coinIconAnim);
        coinIcon.show();
        
        gameStartTime = System.currentTimeMillis(); // Record start time
        // Adjust time limit based on level difficulty
        if (currentLevel == 1) {
            gameTimeLimit = 150000;  // 2:30 minutes for Level 1
        } else if (currentLevel == 2) {
            gameTimeLimit = 105000;  // 1:45 minutes for Level 2
        }
        remainingTime = gameTimeLimit;
        coinsCollected = 0;
        gameCompleted = false;
        timeExpired = false;
        goalReached = false;
    }

    // Load all player animations from sprite sheets
    private void initPlayerAnimations() {
        idleAnim = new Animation();
        idleAnim.loadAnimationFromSheet("images/idle.png", 4, 1, 150); // 4 frames, 150ms each

        walkAnim = new Animation();
        walkAnim.loadAnimationFromSheet("images/Walk.png", 8, 1, 100); // 8 frames, 100ms each

        jumpAnim = new Animation();
        jumpAnim.loadAnimationFromSheet("images/Jump.png", 6, 1, 100); // 6 frames, 100ms each

        attackAnim = new Animation();
        attackAnim.loadAnimationFromSheet("images/Attack.png", 5, 1, 50); // 5 frames, 50ms each

        shieldAnim = new Animation();
        shieldAnim.loadAnimationFromSheet("images/Defend.png", 5, 1, 150); // 5 frames, 150ms each

        // Load heart animation for lives display
        heartAnim = new Animation();
        heartAnim.loadAnimationFromSheet("images/heart_animated_1.png", 5, 1, 150);
    }
    private void playBackgroundMusic(String musicPath) {
        // Stop any currently playing music
        stopBackgroundMusic();
        
        // Start new background music if not muted
        if (!isMuted) {
            backgroundMusic = new Sound(musicPath);
            musicInitialized = true;
            
            // Play in a separate thread to avoid blocking game
            new Thread(() -> {
                backgroundMusic.start();
                
                // Loop the music when it finishes
                while (!isMuted && currentState != GameState.GAME_OVER) {
                    try {
                        Thread.sleep(100);
                        if (backgroundMusic.finished) {
                            backgroundMusic = new Sound(musicPath);
                            backgroundMusic.start();
                        }
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }).start();
        }
    }

    // Add this method to stop background music
    private void stopBackgroundMusic() {
        if (musicInitialized && backgroundMusic != null) {
            backgroundMusic.finished = true;
            musicInitialized = false;
        }
    }

    // Modify your setMuted method to handle background music
    private void toggleMute() {
        isMuted = !isMuted;
        muteButton.setAnimationFrame(isMuted ? 0 : 1);
        Sound.setMuted(isMuted);
        
        // Handle background music based on mute state
        if (isMuted) {
            stopBackgroundMusic();
        } else {
            // Resume music for current game state
            if (currentState == GameState.TITLE_SCREEN) {
                playBackgroundMusic(TITLE_MUSIC);
            } else if (currentState == GameState.PLAYING) {
                playBackgroundMusic(currentLevel == 1 ? LEVEL1_MUSIC : LEVEL2_MUSIC);
            }
        }
    }

    // Save the original map state for resetting purposes
    private void saveOriginalMapState() {
        int width = tmap.getMapWidth();
        int height = tmap.getMapHeight();
        originalMapData = new char[height][width];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Tile tile = tmap.getTile(x, y);
                originalMapData[y][x] = (tile != null) ? tile.getCharacter() : '.'; // '.' for empty
            }
        }
    }

    // Reset map to its original state
    private void resetMapState() {
        int width = tmap.getMapWidth();
        int height = tmap.getMapHeight();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                tmap.setTileChar(originalMapData[y][x], x, y);
            }
        } 
    }

    // Initialize parallax background layers for both levels
    private void initParallaxBackgrounds() {
        // Level 1 backgrounds
        Animation[] level1BgAnimations = new Animation[4];
        for (int i = 0; i < 4; i++) {
            level1BgAnimations[i] = new Animation();
            level1BgAnimations[i].addFrame(loadImage("images/" + (i + 1) + ".png"), 1000);
            level1BackgroundLayers[i] = new Sprite(level1BgAnimations[i]);
            level1BackgroundLayers[i].setPosition(0, 0);
            level1BackgroundLayers[i].show();
        }

        // Level 2 backgrounds
        Animation[] level2BgAnimations = new Animation[4];
        for (int i = 0; i < 4; i++) {
            level2BgAnimations[i] = new Animation();
            level2BgAnimations[i].addFrame(loadImage("images/bg_" + (i + 1) + ".png"), 1000);
            level2BackgroundLayers[i] = new Sprite(level2BgAnimations[i]);
            level2BackgroundLayers[i].setPosition(0, 0);
            level2BackgroundLayers[i].show();
        }
    }

    // Handle mouse clicks based on current game state
    @Override
    public void mouseClicked(MouseEvent e) {
        Sound clickSound = new Sound("sounds/mouse_click.wav"); // Play click sound
        clickSound.start();
        int x = e.getX();
        int y = e.getY();
        
        switch (currentState) {
            case TITLE_SCREEN:
                for (int i = 0; i < titleOptionRects.length; i++) {
                    if (titleOptionRects[i].contains(x, y)) {
                        titleSelection = i;
                        selectTitleOption(); // Execute selected option
                        break;
                    }
                }
                break;
            case PAUSED:
                for (int i = 0; i < pauseOptionRects.length; i++) {
                    if (pauseOptionRects[i].contains(x, y)) {
                        pauseSelection = i;
                        selectPauseOption(); // Execute selected option
                        break;
                    }
                }
                break;
            case LEVEL_COMPLETE:
                Rectangle nextLevelButton = new Rectangle(getWidth() / 2 - 100, getHeight() / 2 + 100, 200, 50);
                if (nextLevelButton.contains(x, y)) {
                    goToNextLevel(); // Proceed to next level
                }
                break;
            case HOW_TO_PLAY:
                currentState = GameState.TITLE_SCREEN; // Return to title screen
                break;
            case GAME_OVER:
                initialiseGame(); // Restart game
                currentState = GameState.PLAYING;
                break;
            case PLAYING:
                Rectangle largerPauseRect = new Rectangle(getWidth() - 70, 0, 70, 70);
                Rectangle largerMuteRect = new Rectangle(getWidth() - 120, 0, 70, 70);
                if (largerPauseRect.contains(x, y)) {
                    currentState = GameState.PAUSED; // Pause the game
                    pauseSelection = 0;
                } else if (largerMuteRect.contains(x, y)) {
                    isMuted = !isMuted; // Toggle mute state
                    muteButton.setAnimationFrame(isMuted ? 0 : 1);
                    Sound.setMuted(isMuted);
                
        } else if (largerMuteRect.contains(x, y)) {
            toggleMute();
        }
                break;
        }
    }

    // Update menu selection or button scale based on mouse position
    @Override
    public void mouseMoved(MouseEvent e) {
        int x = e.getX();
        int y = e.getY();
        
        switch (currentState) {
            case TITLE_SCREEN:
                for (int i = 0; i < titleOptionRects.length; i++) {
                    if (titleOptionRects[i].contains(x, y)) {
                        titleSelection = i; // Highlight hovered option
                        break;
                    }
                }
                break;
            case PAUSED:
                for (int i = 0; i < pauseOptionRects.length; i++) {
                    if (pauseOptionRects[i].contains(x, y)) {
                        pauseSelection = i; // Highlight hovered option
                        break;
                    }
                }
                break;
            case PLAYING:
                Rectangle largerPauseRect = new Rectangle(getWidth() - 70, 0, 70, 70);
                Rectangle largerMuteRect = new Rectangle(getWidth() - 120, 0, 70, 70);
                // Scale up buttons when hovered
                pauseButton.setScale(largerPauseRect.contains(x, y) ? 1.2f : 1.0f);
                muteButton.setScale(largerMuteRect.contains(x, y) ? 1.2f : 1.0f);
                break;
        }
    }

    // Empty implementations required by MouseListener/MouseMotionListener
    @Override public void mousePressed(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
    @Override public void mouseDragged(MouseEvent e) {}
    
    // Setup initial game state and reset variables
    public void initialiseGame() {
        total = 0;
        // Load appropriate map based on level
        if (currentLevel == 1) {
            tmap.loadMap("maps", "map.txt");
        } else if (currentLevel == 2) {
            tmap.loadMap("maps", "map2.txt");
        }
        saveOriginalMapState();

        countTotalEnemies();            // Count enemies in the map
        player.setPosition(200, 200);   // Set player starting position
        player.setVelocity(0, 0);       // Reset player velocity
        player.show();

        updatePlayerAnimation("idle");  // Start with idle animation
        facingRight = true;

        // Reset background positions
        Sprite[] activeBackgroundLayers = (currentLevel == 1) ? level1BackgroundLayers : level2BackgroundLayers;
        for (Sprite bg : activeBackgroundLayers) {
            bg.setPosition(0, 0);
            bg.setVelocity(0, 0);
        }

        // Reset player state flags
        isDead = false;
        showDeathMessage = false;
        deathMessageTimer = 0;
        jumping = false;
        canDoubleJump = true;
        doubleJumping = false;
        moveLeft = false;
        moveRight = false;
        shielding = false;
        attacking = false;

        resetMapState();                // Restore map to original state
        initScoreAndTimer();            // Setup score and timer

        lives = 3;                      // Reset lives
        updateLifeSprites();            // Update life display

        // Reposition UI buttons
        pauseButton.setPosition(getWidth() - 60, 10);
        muteButton.setPosition(getWidth() - 110, 10);
        pauseButtonRect.setLocation(getWidth() - 60, 10);
        muteButtonRect.setLocation(getWidth() - 110, 10);

        // Initialize menu option hitboxes
        titleOptionRects = new Rectangle[titleOptions.length];
        pauseOptionRects = new Rectangle[pauseOptions.length];
        for (int i = 0; i < titleOptionRects.length; i++) {
            titleOptionRects[i] = new Rectangle(getWidth() / 2 - 140, 150 + i * 60, 280, 50);
        }
        for (int i = 0; i < pauseOptionRects.length; i++) {
            pauseOptionRects[i] = new Rectangle(getWidth() / 2 - 140, 190 + i * 60, 280, 50);
        }
        enemiesDefeated = 0;
        levelCompleted = false;
        enemies.clear();
        countTotalEnemies();            // Recount enemies after reset
    }

    // Check if level completion conditions are met
    private void checkLevelCompletion() {
        if (coinsCollected >= GOAL_COINS && enemiesDefeated >= totalEnemies && !levelCompleted) {
            currentState = GameState.LEVEL_COMPLETE; // Show level complete screen
            Sound levelCompleteSound = new Sound("sounds/level_complete.wav");
            levelCompleteSound.start();
        }
    }

    // Count total enemies in the map and initialize enemy objects
    private void countTotalEnemies() {
        totalEnemies = 0;
        enemies.clear();
        
        for (int y = 0; y < tmap.getMapHeight(); y++) {
            for (int x = 0; x < tmap.getMapWidth(); x++) {
                Tile tile = tmap.getTile(x, y);
                if (tile != null) {
                    char tileChar = tile.getCharacter();
                    if (tileChar == '!') { // Ground enemy
                        Enemy enemy = new Enemy(x * tmap.getTileWidth(), y * tmap.getTileHeight(), Enemy.EnemyType.GROUND);
                        enemies.add(enemy);
                        totalEnemies++;
                        tmap.setTileChar('.', x, y); // Remove enemy from map
                    } else if (tileChar == '@' && currentLevel == 2) { // Bat enemy in Level 2
                        Enemy enemy = new Enemy(x * tmap.getTileWidth(), y * tmap.getTileHeight(), Enemy.EnemyType.BAT);
                        enemies.add(enemy);
                        totalEnemies++;
                        tmap.setTileChar('.', x, y);
                    }
                }
            }
        }
    }
   
    // Update player animation based on current state
    private void updatePlayerAnimation(String animState) {
        if (currentAnimState.equals(animState)) {
            return; // No change needed if state is the same
        }

        currentAnimState = animState;
        Animation newAnim = idleAnim;

        // Select appropriate animation
        switch (animState) {
            case "idle":    newAnim = idleAnim;   break;
            case "walk":    newAnim = walkAnim;   break;
            case "jump":    newAnim = jumpAnim;   break;
            case "attack":  newAnim = attackAnim; attackAnim.setAnimationFrame(0); break;
            case "shield":  newAnim = shieldAnim; shieldAnim.setAnimationFrame(0); break;
        }

        player.setAnimation(newAnim); // Apply new animation to player
    }

    // Main drawing method for rendering game state
    public void draw(Graphics2D g) {
        g.setColor(Color.white);
        g.fillRect(0, 0, getWidth(), getHeight()); // Clear screen with white

        switch (currentState) {
            case TITLE_SCREEN:  drawTitleScreen(g); break;
            case HOW_TO_PLAY:   drawHowToPlayScreen(g); break;
            case PAUSED:        drawGameScreen(g); drawPauseMenu(g); break;
            case PLAYING:       drawGameScreen(g); break;
            case LEVEL_COMPLETE: drawGameScreen(g); drawLevelCompleteDialog(g); break;
            case GAME_OVER:     drawGameScreen(g); drawGameOverScreen(g); break;
        }
    }

    // Draw level completion dialog
    private void drawLevelCompleteDialog(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 180)); // Semi-transparent overlay
        g.fillRect(0, 0, getWidth(), getHeight());

        // Draw completion message
        g.setColor(new Color(130, 100, 180));
        g.setFont(new Font("Arial", Font.BOLD, 36));
        String victoryText = "LEVEL " + currentLevel + " COMPLETED!";
        int victoryX = getWidth() / 2 - g.getFontMetrics().stringWidth(victoryText) / 2;
        g.drawString(victoryText, victoryX, getHeight() / 2 - 50);

        // Show stats
        g.setFont(new Font("Arial", Font.PLAIN, 24));
        g.setColor(unselectedColor);
        g.drawString("Coins Collected: " + coinsCollected + "/" + GOAL_COINS, getWidth() / 2 - 150, getHeight() / 2);
        g.drawString("Enemies Defeated: " + enemiesDefeated + "/" + totalEnemies, getWidth() / 2 - 150, getHeight() / 2 + 40);

        // Draw "Next Level" button
        int buttonX = getWidth() / 2 - 100;
        int buttonY = getHeight() / 2 + 100;
        int buttonWidth = 200;
        int buttonHeight = 50;
        String buttonText = "Next Level";
        int textWidth = g.getFontMetrics(menuFont).stringWidth(buttonText);

        Rectangle buttonRect = new Rectangle(buttonX, buttonY, buttonWidth, buttonHeight);
        Point mousePos = getMousePosition();
        boolean isHovered = mousePos != null && buttonRect.contains(mousePos);

        g.setFont(menuFont);
        if (isHovered) {
            g.setColor(hoverColor);
            g.fillRoundRect(buttonX - 10, buttonY - 10, buttonWidth + 20, buttonHeight + 20, 20, 20);
            g.setColor(selectedColor);
            g.drawRoundRect(buttonX - 10, buttonY - 10, buttonWidth + 20, buttonHeight + 20, 20, 20);
            g.setColor(unselectedColor);
        } else {
            g.setColor(new Color(130, 100, 180));
            g.fillRoundRect(buttonX, buttonY, buttonWidth, buttonHeight, 15, 15);
            g.setColor(selectedColor);
            g.drawRoundRect(buttonX, buttonY, buttonWidth, buttonHeight, 15, 15);
            g.setColor(unselectedColor);
        }
        int textX = buttonX + (buttonWidth - textWidth) / 2;
        int textY = buttonY + (buttonHeight + g.getFontMetrics().getAscent()) / 2 - 5;
        g.drawString(buttonText, textX, textY);
    }

    // Draw title screen with menu options
    private void drawTitleScreen(Graphics2D g) {
        titleBackground.draw(g);
        g.setColor(menuBackgroundColor);
        g.fillRect(0, 0, getWidth(), getHeight());

        // Draw game title
        g.setFont(titleFont);
        String titleText = "KNIGHT'S JOURNEY";
        int titleX = getWidth() / 2 - g.getFontMetrics().stringWidth(titleText) / 2;
        g.setColor(Color.BLACK);
        g.drawString(titleText, titleX + 2, 122);
        g.setColor(selectedColor);
        g.drawString(titleText, titleX, 120);

        // Draw menu options
        g.setFont(menuFont);
        for (int i = 0; i < titleOptions.length; i++) {
            int optionY = 200 + i * 60;
            String optionText = titleOptions[i];
            int textWidth = g.getFontMetrics().stringWidth(optionText);
            int optionX = getWidth() / 2 - textWidth / 2;

            if (i == titleSelection) {
                g.setColor(hoverColor);
                g.fillRoundRect(optionX - 25, optionY - 30, textWidth + 50, 45, 20, 20);
                g.setColor(selectedColor);
                g.drawRoundRect(optionX - 25, optionY - 30, textWidth + 50, 45, 20, 20);
                g.setColor(unselectedColor);
            } else {
                g.setColor(unselectedColor);
            }
            g.drawString(optionText, optionX, optionY);
        }

        // Draw instructions
        g.setFont(smallFont);
        g.setColor(unselectedColor);
        String instruction = "Use UP/DOWN or mouse to select, ENTER or click to confirm";
        int instrWidth = g.getFontMetrics().stringWidth(instruction);
        g.drawString(instruction, getWidth() / 2 - instrWidth / 2, getHeight() - 30);
    }

    // Draw pause menu overlay
    private void drawPauseMenu(Graphics2D g) {
        g.setColor(menuBackgroundColor);
        g.fillRect(0, 0, getWidth(), getHeight());

        // Draw "Paused" title
        g.setFont(titleFont);
        String pauseText = "PAUSED";
        int pauseX = getWidth() / 2 - g.getFontMetrics().stringWidth(pauseText) / 2;
        g.setColor(Color.BLACK);
        g.drawString(pauseText, pauseX + 2, 152);
        g.setColor(selectedColor);
        g.drawString(pauseText, pauseX, 150);

        // Draw pause options
        g.setFont(menuFont);
        for (int i = 0; i < pauseOptions.length; i++) {
            int optionY = 220 + i * 60;
            String optionText = pauseOptions[i];
            int textWidth = g.getFontMetrics().stringWidth(optionText);
            int optionX = getWidth() / 2 - textWidth / 2;

            if (i == pauseSelection) {
                g.setColor(hoverColor);
                g.fillRoundRect(optionX - 25, optionY - 30, textWidth + 50, 45, 20, 20);
                g.setColor(selectedColor);
                g.drawRoundRect(optionX - 25, optionY - 30, textWidth + 50, 45, 20, 20);
                g.setColor(unselectedColor);
            } else {
                g.setColor(unselectedColor);
            }
            g.drawString(optionText, optionX, optionY);
        }
    }

    // Draw score and timer HUD elements
    private void drawScoreAndTimer(Graphics2D g) {
        int margin = 20;
        
        // Draw timer panel
        int timerWidth = 140;
        int timerX = getWidth() / 2 - timerWidth / 2;
        g.setColor(menuBackgroundColor);
        g.fillRoundRect(timerX, margin, timerWidth, 40, 15, 15);
        g.setColor(selectedColor);
        g.drawRoundRect(timerX, margin, timerWidth, 40, 15, 15);
        
        g.setFont(menuFont);
        g.setColor(remainingTime < 30000 ? Color.RED : unselectedColor); // Red if less than 30s
        String timeString = formatTime(remainingTime);
        int timeWidth = g.getFontMetrics().stringWidth(timeString);
        g.drawString(timeString, timerX + (timerWidth - timeWidth) / 2, margin + 30);

        // Draw coin panel
        int coinPanelWidth = 140;
        int coinPanelY = margin + 50;
        g.setColor(menuBackgroundColor);
        g.fillRoundRect(margin, coinPanelY, coinPanelWidth, 40, 15, 15);
        g.setColor(selectedColor);
        g.drawRoundRect(margin, coinPanelY, coinPanelWidth, 40, 15, 15);
        
        coinIcon.setPosition(margin + 15, coinPanelY + 10);
        coinIcon.draw(g);
        
        g.setFont(smallFont);
        g.setColor(unselectedColor);
        g.drawString("× " + coinsCollected + "/" + GOAL_COINS, margin + 45, coinPanelY + 25);
    }
    
    // Draw the main game screen
    private void drawGameScreen(Graphics2D g) {
        int xo = -(int) player.getX() + 200; // Center player horizontally
        int yo = 0; // No vertical offset

        // Constrain camera to map boundaries
        int mapWidth = tmap.getPixelWidth();
        int screenWidth = getWidth();
        if (xo > 0) xo = 0;
        if (xo < -(mapWidth - screenWidth)) xo = -(mapWidth - screenWidth);

        // Draw parallax backgrounds
        Sprite[] activeBackgroundLayers = (currentLevel == 1) ? level1BackgroundLayers : level2BackgroundLayers;
        for (int i = 0; i < activeBackgroundLayers.length; i++) {
            int parallaxXOffset = (int) (xo * parallaxSpeeds[i]);
            activeBackgroundLayers[i].setOffsets(parallaxXOffset, 0);
            activeBackgroundLayers[i].draw(g);
        }

        // Draw enemies
        for (Enemy enemy : enemies) {
            enemy.draw(g, xo, 0);
        }

        // Draw tile map
        tmap.draw(g, xo, yo);

        // Draw player, flipping if facing left
        player.setOffsets(xo, yo);
        if (!facingRight) {
            g.translate((player.getX() + player.getWidth() / 2) + xo, 0);
            g.scale(-1, 1);
            g.translate(-(player.getX() + player.getWidth() / 2) - xo, 0);
            player.draw(g);
            g.translate((player.getX() + player.getWidth() / 2) + xo, 0);
            g.scale(-1, 1);
            g.translate(-(player.getX() + player.getWidth() / 2) - xo, 0);
        } else {
            player.draw(g);
        }

        // Draw HUD elements
        drawScoreAndTimer(g);
        g.setColor(Color.darkGray);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString(String.format("Score: %d", total / 100), getWidth() - 100, 30);
        drawLives(g);

        // Draw debug information if enabled
        if (debug) {
            tmap.drawBorder(g, xo, yo, Color.black);
            g.setColor(Color.red);
            player.drawBoundingBox(g);
            drawCollidedTiles(g, tmap, xo, yo);
            g.setColor(Color.green);
            for (Enemy enemy : enemies) {
                Sprite enemySprite = enemy.getSprite();
                enemySprite.setOffsets(xo, 0);
                enemySprite.drawBoundingCircle(g);
            }
        }

        pauseButton.draw(g);
        muteButton.draw(g);
    }

    // Draw game over screen overlay
    private void drawGameOverScreen(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, getWidth(), getHeight());
        
        g.setFont(new Font("Arial", Font.BOLD, 36));
        if (levelCompleted) {
            g.setColor(Color.YELLOW);
            g.drawString("LEVEL " + (currentLevel-1) + " COMPLETE!", getWidth() / 2 - 180, getHeight() / 2 - 20);
            g.setFont(new Font("Arial", Font.PLAIN, 24));
            g.drawString("Press SPACE BAR to start Level " + currentLevel, getWidth() / 2 - 150, getHeight() / 2 + 20);
        } else if (gameCompleted) {
            g.setColor(Color.YELLOW);
            g.drawString("COMING SOON!", getWidth() / 2 - 90, getHeight() / 2 - 20);
        } else if (timeExpired) {
            g.setColor(Color.RED);
            g.drawString("TIME'S UP!", getWidth() / 2 - 100, getHeight() / 2 - 20);
            g.setFont(new Font("Arial", Font.PLAIN, 24));
            g.drawString("You collected " + coinsCollected + " out of " + GOAL_COINS + " coins.", 
                    getWidth() / 2 - 150, getHeight() / 2 + 20);
        } else if (showDeathMessage) {
            g.setColor(Color.RED);
            g.drawString("YOU DIED!", getWidth() / 2 - 90, getHeight() / 2 - 20);
        }
        
        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.setColor(Color.WHITE);
        g.drawString("Press SPACE BAR to restart", getWidth() / 2 - 100, getHeight() / 2 + 60);
        currentState = GameState.GAME_OVER;
        stopBackgroundMusic();
    }

    // Increment enemies defeated and check for level completion
    private void defeatEnemy() {
        enemiesDefeated++;
        checkLevelCompletion();
    }

    // Update game state based on elapsed time
    public void update(long elapsed) {
        switch (currentState) {
            case TITLE_SCREEN:  updateTitleScreen(elapsed); break;
            case PLAYING:       updateGame(elapsed); break;
            case PAUSED:        break; // No updates while paused
            case GAME_OVER:     updateGameOver(elapsed); break;
            case LEVEL_COMPLETE: break; // No updates in level complete state
        }
    }

    // Draw player lives with fade effect for losing a life
    private void drawLives(Graphics2D g) {
        for (int i = 0; i < lifeSprites.size(); i++) {
            Sprite life = lifeSprites.get(i);
            life.setX(10 + i * 30); // Position hearts horizontally
            life.setY(30);
            
            if (fadingHeart && i == fadingHeartIndex) {
                float fadeProgress = (float) heartFadeTimer / HEART_FADE_DURATION;
                int alpha = (int) (255 * (1.0f - fadeProgress)); // Calculate transparency
                if (alpha < 0) alpha = 0;
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha / 255f));
                life.draw(g);
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f)); // Reset opacity
            } else {
                life.draw(g); // Draw normally
            }
        }
    }

    // Draw tiles player is colliding with (debug mode)
    public void drawCollidedTiles(Graphics2D g, TileMap map, int xOffset, int yOffset) {
        if (collidedTiles.size() > 0) {
            int tileWidth = map.getTileWidth();
            int tileHeight = map.getTileHeight();
            g.setColor(Color.blue);
            for (Tile t : collidedTiles) {
                g.drawRect(t.getXC() + xOffset, t.getYC() + yOffset, tileWidth, tileHeight);
            }
        }
    }

    // Update title screen animations
    private void updateTitleScreen(long elapsed) {
        Sprite[] activeBackgroundLayers = (currentLevel == 1) ? level1BackgroundLayers : level2BackgroundLayers;
        for (Sprite bg : activeBackgroundLayers) {
            bg.update(elapsed); // Update background animations
        }
    }
    
    // Update game over state (e.g., death message timer)
    private void updateGameOver(long elapsed) {
        if (showDeathMessage) {
            deathMessageTimer += elapsed;
            if (deathMessageTimer >= DEATH_MESSAGE_DURATION) {
                showDeathMessage = false;
                if (isDead) {
                    initialiseGame(); // Restart game after death
                    currentState = GameState.PLAYING;
                }
            }
        }
    }

    // Update remaining time and handle expiration
    private void updateTimer(long elapsed) {
        if (!gameCompleted && !timeExpired) {
            remainingTime = gameTimeLimit - (System.currentTimeMillis() - gameStartTime);
            if (remainingTime <= 0) {
                remainingTime = 0;
                handleTimeExpiration(); // Trigger time-out event
            }
        }
    }

    // Main game update loop
    private void updateGame(long elapsed) {
        total += elapsed;

        // Update attack timer
        if (attacking) {
            attackTimer += elapsed;
            if (attackTimer >= ATTACK_DURATION) {
                attacking = false;
                attackTimer = 0;
            }
        }

        // Update shield timer
        if (shielding) {
            shieldTimer += elapsed;
            if (shieldTimer >= SHIELD_DURATION) {
                shielding = false;
                shieldTimer = 0;
            }
        }

        // Apply gravity when not shielding
        if (!shielding) {
            player.setVelocityY(player.getVelocityY() + (gravity * elapsed));
        }

        // Update all enemies
        for (Iterator<Enemy> iterator = enemies.iterator(); iterator.hasNext(); ) {
            Enemy enemy = iterator.next();
            enemy.update(elapsed, player, tmap);
            
            // Check for player attack hitting enemy
            if (attacking) {
                Rectangle playerBounds = new Rectangle(
                    (int)player.getX(), (int)player.getY(), player.getWidth(), player.getHeight());
                Rectangle enemyBounds = new Rectangle(
                    (int)enemy.getSprite().getX(), (int)enemy.getSprite().getY(), 
                    enemy.getSprite().getWidth(), enemy.getSprite().getHeight());
                
                playerBounds.grow(5, 5); // Small attack range
                float distanceX = Math.abs(player.getX() - enemy.getSprite().getX());
                float distanceY = Math.abs(player.getY() - enemy.getSprite().getY());
                float maxAttackDistance = 50.0f;

                if (playerBounds.intersects(enemyBounds) && 
                    distanceX < maxAttackDistance && distanceY < maxAttackDistance) {
                    enemy.takeDamage();
                    enemy.getSprite().setVelocityX(facingRight ? -0.3f : 0.3f); // Knockback
                    if (enemy.isDead()) {
                        defeatEnemy();
                        iterator.remove(); // Remove defeated enemy
                        Sound enemyDeathSound = new Sound("sounds/enemy_death.wav", Sound.FilterType.ECHO);
                        enemyDeathSound.start();
                    }
                }
            }

            // Update heart fade animation
            if (fadingHeart) {
                heartFadeTimer += elapsed;
                if (heartFadeTimer >= HEART_FADE_DURATION) {
                    fadingHeart = false;
                    lives--;
                    updateLifeSprites();
                    if (lives <= 0) {
                        playerDies(lastDamageCause); // Player dies if no lives left
                    }
                    heartFadeTimer = 0;
                    fadingHeartIndex = -1;
                }
            }

            // Check for enemy damaging player
            if (!shielding) {
                Rectangle playerBounds = new Rectangle(
                    (int)player.getX(), (int)player.getY(), player.getWidth(), player.getHeight());
                Rectangle enemyBounds = new Rectangle(
                    (int)enemy.getSprite().getX(), (int)enemy.getSprite().getY(), 
                    enemy.getSprite().getWidth(), enemy.getSprite().getHeight());
                
                float distanceX = Math.abs(player.getX() - enemy.getSprite().getX());
                float distanceY = Math.abs(player.getY() - enemy.getSprite().getY());
                float maxDamageDistance = 30.0f;

                if (playerBounds.intersects(enemyBounds) && 
                    distanceX < maxDamageDistance && distanceY < maxDamageDistance) {
                    lastDamageCause = "enemy";
                    takeDamage();
                }
            }
        }

        updatePlayerMovement(elapsed);
        updateTimer(elapsed);
        updatePlayerState();
        updateParallaxBackgrounds(elapsed);

        player.update(elapsed);

        handleScreenEdge(player, tmap, elapsed); // Prevent falling off map
        checkTileCollision(player, tmap);        // Handle tile interactions
    }
    
    // Format remaining time as MM:SS
    private String formatTime(long timeInMillis) {
        int seconds = (int) (timeInMillis / 1000) % 60;
        int minutes = (int) (timeInMillis / 60000);
        return String.format("%d:%02d", minutes, seconds);
    }

    // Update player movement based on input
    private void updatePlayerMovement(long elapsed) {
        float newVelocityX = 0;

        if (attacking || shielding) {
            return; // No movement during attack or shield
        }

        if (moveLeft) {
            newVelocityX = -moveSpeed;
            facingRight = false;
        } else if (moveRight) {
            newVelocityX = moveSpeed;
            facingRight = true;
        }

        player.setVelocityX(newVelocityX);
    }
    
    // Update player animation state
    private void updatePlayerState() {
        if (attacking) {
            updatePlayerAnimation("attack");
        } else if (shielding) {
            updatePlayerAnimation("shield");
        } else if (!grounded) {
            updatePlayerAnimation("jump");
        } else if (moveLeft || moveRight) {
            updatePlayerAnimation("walk");
        } else {
            updatePlayerAnimation("idle");
        }
    }

    // Update parallax backgrounds
    private void updateParallaxBackgrounds(long elapsed) {
        Sprite[] activeBackgroundLayers = (currentLevel == 1) ? level1BackgroundLayers : level2BackgroundLayers;
        for (Sprite bg : activeBackgroundLayers) {
            bg.update(elapsed);
        }
    }

    // Handle player falling off the bottom of the map
    public void handleScreenEdge(Sprite s, TileMap tmap, long elapsed) {
        float difference = s.getY() + s.getHeight() - tmap.getPixelHeight();
        if (difference > 0) {
            s.setY(tmap.getPixelHeight() - s.getHeight() - (int) difference);
            s.setVelocityY(-s.getVelocityY() * 0.2f); // Bounce slightly
            grounded = true;
        }
    }

    // Handle key press events
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        switch (currentState) {
            case TITLE_SCREEN:  handleTitleScreenKeyPress(key); break;
            case HOW_TO_PLAY:
                if (key == KeyEvent.VK_ENTER || key == KeyEvent.VK_ESCAPE) {
                    currentState = GameState.TITLE_SCREEN;
                }
                break;
            case PLAYING:       handleGameKeyPress(key); break;
            case PAUSED:        handlePauseMenuKeyPress(key); break;
            case LEVEL_COMPLETE:
                if (key == KeyEvent.VK_ENTER) {
                    goToNextLevel();
                }
                break;
            case GAME_OVER:
                if (key == KeyEvent.VK_ENTER || key == KeyEvent.VK_SPACE) {
                    initialiseGame();
                    currentState = GameState.PLAYING;
                }
                break;
        }
    }

    // Handle key presses on title screen
    private void handleTitleScreenKeyPress(int key) {
        switch (key) {
            case KeyEvent.VK_UP:
                titleSelection = (titleSelection > 0) ? titleSelection - 1 : titleOptions.length - 1;
                break;
            case KeyEvent.VK_DOWN:
                titleSelection = (titleSelection < titleOptions.length - 1) ? titleSelection + 1 : 0;
                break;
            case KeyEvent.VK_ENTER:
                selectTitleOption();
                break;
            case KeyEvent.VK_ESCAPE:
                stop(); // Exit game
                break;
        }
    }

    // Execute selected title menu option
    private void selectTitleOption() {
        switch (titleSelection) {
            case 0: // Start Game
                initialiseGame();
                currentState = GameState.PLAYING;
                playBackgroundMusic(currentLevel == 1 ? LEVEL1_MUSIC : LEVEL2_MUSIC);
                break;
            case 1: // How to Play
                currentState = GameState.HOW_TO_PLAY;
                break;
            case 2: // Quit
                stop();
                break;
        }
    }

    // Draw "How to Play" instructions screen
    private void drawHowToPlayScreen(Graphics2D g) {
        titleBackground.draw(g);
        g.setColor(menuBackgroundColor);
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setFont(titleFont);
        String howToText = "HOW TO PLAY";
        int titleX = getWidth() / 2 - g.getFontMetrics().stringWidth(howToText) / 2;
        g.setColor(Color.BLACK);
        g.drawString(howToText, titleX + 2, 82);
        g.setColor(selectedColor);
        g.drawString(howToText, titleX, 80);

        g.setFont(menuFont);
        g.setColor(unselectedColor);
        String[] instructions = {
            "Controls:",
            "- Arrow keys: Move left/right",
            "- Up Arrow: Jump (double jump available)",
            "- Space: Attack",
            "- S: Shield",
            "- Esc: Pause",
            "- R: Restart"
        };
        
        for (int i = 0; i < instructions.length; i++) {
            g.drawString(instructions[i], 100, 150 + i * 40);
        }

        g.setFont(smallFont);
        String returnText = "Press ENTER to return to title screen";
        int returnWidth = g.getFontMetrics().stringWidth(returnText);
        g.drawString(returnText, getWidth() / 2 - returnWidth / 2, getHeight() - 30);
    }

    // Handle key presses in pause menu
    private void handlePauseMenuKeyPress(int key) {
        switch (key) {
            case KeyEvent.VK_UP:
                pauseSelection = (pauseSelection > 0) ? pauseSelection - 1 : pauseOptions.length - 1;
                break;
            case KeyEvent.VK_DOWN:
                pauseSelection = (pauseSelection < pauseOptions.length - 1) ? pauseSelection + 1 : 0;
                break;
            case KeyEvent.VK_ENTER:
                selectPauseOption();
                break;
            case KeyEvent.VK_ESCAPE:
                currentState = GameState.PLAYING; // Resume game
                break;
        }
    }

    // Execute selected pause menu option
    private void selectPauseOption() {
        switch (pauseSelection) {
            case 0: // Resume
                currentState = GameState.PLAYING;
                if (!isMuted) {
                    playBackgroundMusic(currentLevel == 1 ? LEVEL1_MUSIC : LEVEL2_MUSIC);
                }
                break;
            case 1: // Restart
                initialiseGame();
                currentState = GameState.PLAYING;
                break;
            case 2: // Quit to Title
                currentState = GameState.TITLE_SCREEN;
                break;
        }
    }

    // Handle key presses during gameplay
    private void handleGameKeyPress(int key) {
        switch (key) {
            case KeyEvent.VK_UP:
                if (grounded && !jumping) {
                    jumping = true;
                    grounded = false;
                    player.setVelocityY(jumpVelocity);
                    Sound jumpSound = new Sound("sounds/JUMP_M.wav", Sound.FilterType.ECHO);
                    jumpSound.start();
                } else if (jumping && canDoubleJump && !doubleJumping && !grounded) {
                    doubleJumping = true;
                    canDoubleJump = false;
                    player.setVelocityY(jumpVelocity * 0.7f);
                    Sound jumpSound = new Sound("sounds/JUMP_M.wav", Sound.FilterType.ECHO);
                    jumpSound.start();
                }
                break;
            case KeyEvent.VK_LEFT:
                moveLeft = true;
                break;
            case KeyEvent.VK_RIGHT:
                moveRight = true;
                break;
            case KeyEvent.VK_SPACE:
                if (!attacking) {
                    attacking = true;
                    attackTimer = 0;
                    Sound attackSound = new Sound("sounds/attack.wav", Sound.FilterType.FADE);
                    attackSound.start();
                }
                break;
            case KeyEvent.VK_M:
                isMuted = !isMuted;
                muteButton.setAnimationFrame(isMuted ? 0 : 1);
                Sound.setMuted(isMuted);
                break;
            case KeyEvent.VK_S:
                if (!shielding) {
                    shielding = true;
                    shieldTimer = 0;
                    Sound shieldSound = new Sound("sounds/shield.wav", Sound.FilterType.REVERSE);
                    shieldSound.start();
                }
                break;
            case KeyEvent.VK_B:
                debug = !debug; // Toggle debug mode
                break;
            case KeyEvent.VK_R:
                initialiseGame(); // Restart game
                break;
            // Test sound filters
            case KeyEvent.VK_F1:
                Sound testReverse = new Sound("sounds/coin.wav", Sound.FilterType.REVERSE);
                testReverse.start();
                break;
            case KeyEvent.VK_F2:
                Sound testEcho = new Sound("sounds/coin.wav", Sound.FilterType.ECHO);
                testEcho.start();
                break;
            case KeyEvent.VK_F3:
                Sound testFast = new Sound("sounds/coin.wav", Sound.FilterType.PLAY_FAST);
                testFast.start();
                break;
            case KeyEvent.VK_F4:
                Sound testFade = new Sound("sounds/coin.wav", Sound.FilterType.FADE);
                testFade.start();
                break;
        }
    }

    // Check for bounding box collision between two sprites
    public boolean boundingBoxCollision(Sprite s1, Sprite s2) {
        return ((s1.getX() + s1.getWidth() > s2.getX()) && (s1.getX() < s2.getX() + s2.getWidth())
                && (s1.getY() + s1.getHeight() > s2.getY()) && (s1.getY() < s2.getY() + s2.getHeight()));
    }

    // Check and handle collisions with tiles
    public void checkTileCollision(Sprite s, TileMap tmap) {
        collidedTiles.clear();
        grounded = false;

        float sx = s.getX();
        float sy = s.getY();
        float tileWidth = tmap.getTileWidth();
        float tileHeight = tmap.getTileHeight();
        float sWidth = s.getWidth();
        float sHeight = s.getHeight();

        // Calculate tile coordinates player occupies
        int leftTile = (int) (sx / tileWidth);
        int rightTile = (int) ((sx + sWidth - 1) / tileWidth);
        int topTile = (int) (sy / tileHeight);
        int bottomTile = (int) ((sy + sHeight - 1) / tileHeight);

        for (int y = topTile; y <= bottomTile; y++) {
            for (int x = leftTile; x <= rightTile; x++) {
                Tile tile = tmap.getTile(x, y);
                if (tile != null) {
                    char tileChar = tile.getCharacter();
                    char coinChar = (currentLevel == 1) ? 'n' : 'f'; // Different coins per level

                    if (tileChar == coinChar) {
                        coinsCollected++;
                        total += 500; // Increase score
                        tmap.setTileChar('.', x, y); // Remove coin
                        Sound coinSound = new Sound("sounds/coin.wav", Sound.FilterType.ECHO);
                        coinSound.start();
                        if (coinsCollected >= GOAL_COINS) {
                            goalReached = true;
                            checkLevelCompletion();
                        }
                    } else if (tileChar == 'z' || (currentLevel == 2 && tileChar == 'y')) { // Fire hazards
                        if (!shielding) {
                            lastDamageCause = "fire";
                            takeDamage();
                            handleSolidTileCollision(s, tile, tileWidth, tileHeight);
                        }
                    } else if (tileChar != '.') { // Solid tile
                        collidedTiles.add(tile);
                        handleSolidTileCollision(s, tile, tileWidth, tileHeight);
                    }
                }
            }
        }
    }

    // Transition to the next level
    private void goToNextLevel() {
        currentLevel++;
        initialiseGame();
        currentState = GameState.PLAYING;
        playBackgroundMusic(currentLevel == 1 ? LEVEL1_MUSIC : LEVEL2_MUSIC);
    }

    // Handle full game completion
    private void handleGameCompletion() {
        if (goalReached) {
            gameCompleted = true;
            currentState = GameState.GAME_OVER;
            Sound victorySound = new Sound("sounds/victory.wav");
            victorySound.start();
        }
    }

    // Handle time running out
    private void handleTimeExpiration() {
        if (!timeExpired && remainingTime <= 0) {
            timeExpired = true;
            currentState = GameState.GAME_OVER;
            Sound failureSound = new Sound("sounds/FAIL.wav");
            failureSound.start();
        }
    }

    // Resolve collision with solid tiles
    private void handleSolidTileCollision(Sprite s, Tile tile, float tileWidth, float tileHeight) {
        float overlapLeft = (tile.getXC() + tileWidth) - s.getX();
        float overlapRight = (s.getX() + s.getWidth()) - tile.getXC();
        float overlapTop = (tile.getYC() + tileHeight) - s.getY();
        float overlapBottom = (s.getY() + s.getHeight()) - tile.getYC();

        float minOverlap = Math.min(Math.min(overlapLeft, overlapRight), Math.min(overlapTop, overlapBottom));

        // Adjust player position based on smallest overlap
        if (minOverlap == overlapTop) {
            s.setY(tile.getYC() + tileHeight);
            s.setVelocityY(0);
        } else if (minOverlap == overlapBottom) {
            s.setY(tile.getYC() - s.getHeight());
            jumping = false;
            doubleJumping = false;
            canDoubleJump = true;
            grounded = true;
            s.setVelocityY(0);
        } else if (minOverlap == overlapLeft) {
            s.setX(tile.getXC() + tileWidth);
            s.setVelocityX(0);
        } else if (minOverlap == overlapRight) {
            s.setX(tile.getXC() - s.getWidth());
            s.setVelocityX(0);
        }
    }

    // Apply damage to player with cooldown
    private void takeDamage() {
        long currentTime = System.currentTimeMillis();
        if (!isDead && currentTime - lastDamageTime >= DAMAGE_DELAY) {
            if (lives > 0 && !fadingHeart) {
                fadingHeart = true;
                fadingHeartIndex = lives - 1;
                heartFadeTimer = 0;
                lastDamageTime = currentTime;

                player.setVelocityY(jumpVelocity * 0.5f); // Knockback upward
                player.setVelocityX(0);

                Sound damageSound = new Sound("sounds/damage.wav");
                damageSound.start();
            }
        }
    }

    // Update life sprites based on current lives
    private void updateLifeSprites() {
        lifeSprites.clear();
        for (int i = 0; i < lives; i++) {
            Sprite life = new Sprite(heartAnim);
            life.show();
            lifeSprites.add(life);
        }
    }

    // Handle player death
    private void playerDies(String cause) {
        if (isDead) return;

        isDead = true;

        // Play appropriate death sound based on cause
        Sound deathSound;
        if (cause.equals("fire")) {
            deathSound = new Sound("sounds/FIRE.wav", Sound.FilterType.FADE);
        } else if (cause.equals("enemy")) {
            deathSound = new Sound("sounds/player_dead.wav", Sound.FilterType.ECHO);
        } else {
            deathSound = new Sound("sounds/player_dead.wav", Sound.FilterType.FADE);
        }
        deathSound.start();

        player.setVelocity(0, 0); // Stop movement

        showDeathMessage = true;
        deathMessageTimer = 0;
        currentState = GameState.GAME_OVER;
    }

    // Handle key release events
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();

        if (currentState == GameState.PLAYING) {
            switch (key) {
                case KeyEvent.VK_LEFT:  moveLeft = false; break;
                case KeyEvent.VK_RIGHT: moveRight = false; break;
            }
        }
    }
}