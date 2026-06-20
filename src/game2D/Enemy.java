package game2D;

import java.awt.*;

public class Enemy {
    // Enemy states
    public enum EnemyState {
        IDLE,
        WALKING,  // For bat, this will be flying
        ATTACKING,
        HURT,
        DYING
    }

    // Enemy types
    public enum EnemyType {
        GROUND,  // Existing enemy
        BAT      // New bat enemy
    }

    // Enemy sprite and animations
    private Sprite enemySprite;
    private Animation idleAnim;
    private Animation walkAnim;  // For bat: flyingAnim
    private Animation attackAnim;
    private Animation hurtAnim;
    private Animation deathAnim;

    // Enemy properties
    private EnemyState currentState;
    private EnemyType enemyType;
    private boolean facingRight;
    private float moveSpeed = 0.1f;
    private int health;
    private boolean isDead = false;
    private float gravity = 0.0015f; // Same as player's gravity
    private boolean grounded = false; // Only applies to ground enemies

    // Animation timers
    private long stateTimer = 0;
    private final long ATTACK_DURATION = 700;
    private final long HURT_DURATION = 500;
    private final long DEATH_DURATION = 1000;

    public Enemy(float x, float y, EnemyType type) {
        this.enemyType = type;
        this.health = (type == EnemyType.BAT) ? 2 : 3; // Bats have less health
        loadAnimations();
        enemySprite = new Sprite(idleAnim);
        enemySprite.setPosition(x, y);
        enemySprite.show();
        currentState = EnemyState.IDLE;
        facingRight = false;
        if (type == EnemyType.BAT) {
            moveSpeed = 0.15f; // Bats move faster
            gravity = 0; // Bats don't fall
        }
    }

    private void loadAnimations() {
        if (enemyType == EnemyType.GROUND) {
            idleAnim = new Animation();
            idleAnim.loadAnimationFromSheet("images/idle_enemy.png", 8, 1, 150);

            walkAnim = new Animation();
            walkAnim.loadAnimationFromSheet("images/walk_enemy.png", 8, 1, 100);

            attackAnim = new Animation();
            attackAnim.loadAnimationFromSheet("images/Attack_enemy.png", 10, 1, 100);

            hurtAnim = new Animation();
            hurtAnim.loadAnimationFromSheet("images/hurt_enemy.png", 3, 1, 100);

            deathAnim = new Animation();
            deathAnim.loadAnimationFromSheet("images/Death_enemy.png", 10, 1, 100);
            
        } else if (enemyType == EnemyType.BAT) {
        	
            idleAnim = new Animation();
            idleAnim.loadAnimationFromSheet("images/Idle_Bat.png", 12, 1, 100); // 1 row, 7 columns

            walkAnim = new Animation(); // For bats, this is flying
            walkAnim.loadAnimationFromSheet("images/flying_bat.png", 7, 1, 100);

            attackAnim = new Animation();
            attackAnim.loadAnimationFromSheet("images/flying_bat.png", 7, 1, 100); // Same as flying for simplicity

            hurtAnim = new Animation();
            hurtAnim.loadAnimationFromSheet("images/hit_bat.png", 5, 1, 100); // 1 row, 5 columns

            deathAnim = new Animation();
            deathAnim.loadAnimationFromSheet("images/hit_bat.png", 5, 1, 100); // Reuse hit animation
        }
    }

    public void update(long elapsed, Sprite player, TileMap tmap) {
        if (isDead) {
            updateDeathState(elapsed);
            return;
        }

        if (enemyType == EnemyType.GROUND) {
            enemySprite.setVelocityY(enemySprite.getVelocityY() + (gravity * elapsed));
        }

        // Basic enemy AI
        float distanceToPlayer = Math.abs(player.getX() - enemySprite.getX());
        facingRight = player.getX() > enemySprite.getX();

        // State machine
        switch (currentState) {
            case IDLE:
                updateIdleState(elapsed, distanceToPlayer);
                break;
            case WALKING:
                updateWalkingState(elapsed, player);
                break;
            case ATTACKING:
                updateAttackState(elapsed, player);
                break;
            case HURT:
                updateHurtState(elapsed);
                break;
        }

        enemySprite.update(elapsed);
        if (enemyType == EnemyType.GROUND) {
            checkTileCollision(tmap);
        }
    }

    private void updateIdleState(long elapsed, float distanceToPlayer) {
        if (distanceToPlayer < 200 && distanceToPlayer > 50) {
            changeState(EnemyState.WALKING);
        } else if (distanceToPlayer <= 50) {
            changeState(EnemyState.ATTACKING);
        }
    }

    private void updateWalkingState(long elapsed, Sprite player) {
        float moveDirection = facingRight ? moveSpeed : -moveSpeed;
        enemySprite.setVelocityX(moveDirection);
        if (enemyType == EnemyType.BAT) {
            // Bats move vertically towards player
            float verticalDirection = (player.getY() < enemySprite.getY()) ? -moveSpeed : moveSpeed;
            enemySprite.setVelocityY(verticalDirection);
        }

        float distanceToPlayer = Math.abs(player.getX() - enemySprite.getX());
        if (distanceToPlayer <= 50) {
            changeState(EnemyState.ATTACKING);
        }
    }

    private void updateAttackState(long elapsed, Sprite player) {
        stateTimer += elapsed;
        enemySprite.setVelocityX(0);
        if (enemyType == EnemyType.BAT) {
            enemySprite.setVelocityY(0);
        }

        if (stateTimer >= ATTACK_DURATION) {
            stateTimer = 0;
            changeState(EnemyState.WALKING);
        }
    }

    private void updateHurtState(long elapsed) {
        stateTimer += elapsed;
        enemySprite.setVelocityX(0);
        if (enemyType == EnemyType.BAT) {
            enemySprite.setVelocityY(0);
        }

        if (stateTimer >= HURT_DURATION) {
            stateTimer = 0;
            changeState(EnemyState.WALKING);
        }
    }

    private void updateDeathState(long elapsed) {
        stateTimer += elapsed;
        enemySprite.setVelocityX(0);
        if (enemyType == EnemyType.BAT) {
            enemySprite.setVelocityY(0);
        }

        if (stateTimer >= DEATH_DURATION) {
            enemySprite.hide();
        }
    }

    private void changeState(EnemyState newState) {
        if (currentState == newState) return;

        currentState = newState;
        stateTimer = 0;

        switch (newState) {
            case IDLE:
                enemySprite.setAnimation(idleAnim);
                break;
            case WALKING:
                enemySprite.setAnimation(walkAnim);
                break;
            case ATTACKING:
                enemySprite.setAnimation(attackAnim);
                break;
            case HURT:
                enemySprite.setAnimation(hurtAnim);
                break;
            case DYING:
                enemySprite.setAnimation(deathAnim);
                break;
        }
    }

    private void checkTileCollision(TileMap tmap) {
        grounded = false;

        float sx = enemySprite.getX();
        float sy = enemySprite.getY();
        float tileWidth = tmap.getTileWidth();
        float tileHeight = tmap.getTileHeight();
        float sWidth = enemySprite.getWidth();
        float sHeight = enemySprite.getHeight();

        int leftTile = (int) (sx / tileWidth);
        int rightTile = (int) ((sx + sWidth - 1) / tileWidth);
        int topTile = (int) (sy / tileHeight);
        int bottomTile = (int) ((sy + sHeight - 1) / tileHeight);

        for (int y = topTile; y <= bottomTile; y++) {
            for (int x = leftTile; x <= rightTile; x++) {
                Tile tile = tmap.getTile(x, y);

                if (tile != null && tile.getCharacter() != '.' && tile.getCharacter() != 'n' && tile.getCharacter() != 'z' && tile.getCharacter() != 'f') {
                    handleSolidTileCollision(tile, tileWidth, tileHeight);
                }
            }
        }
    }

    private void handleSolidTileCollision(Tile tile, float tileWidth, float tileHeight) {
        float overlapLeft = (tile.getXC() + tileWidth) - enemySprite.getX();
        float overlapRight = (enemySprite.getX() + enemySprite.getWidth()) - tile.getXC();
        float overlapTop = (tile.getYC() + tileHeight) - enemySprite.getY();
        float overlapBottom = (enemySprite.getY() + enemySprite.getHeight()) - tile.getYC();

        float minOverlap = Math.min(Math.min(overlapLeft, overlapRight), Math.min(overlapTop, overlapBottom));

        if (minOverlap == overlapTop) {
            enemySprite.setY(tile.getYC() + tileHeight);
            enemySprite.setVelocityY(0);
        } else if (minOverlap == overlapBottom) {
            enemySprite.setY(tile.getYC() - enemySprite.getHeight());
            enemySprite.setVelocityY(0);
            grounded = true;
        } else if (minOverlap == overlapLeft) {
            enemySprite.setX(tile.getXC() + tileWidth);
            enemySprite.setVelocityX(0);
            facingRight = !facingRight;
        } else if (minOverlap == overlapRight) {
            enemySprite.setX(tile.getXC() - enemySprite.getWidth());
            enemySprite.setVelocityX(0);
            facingRight = !facingRight;
        }
    }

    public void takeDamage() {
        if (isDead) return;

        health--;
        if (health <= 0) {
            die();
        } else {
            changeState(EnemyState.HURT);
        }
    }

    public void die() {
        isDead = true;
        changeState(EnemyState.DYING);
    }

    public Sprite getSprite() {
        return enemySprite;
    }

    public boolean isDead() {
        return isDead;
    }

    public void draw(Graphics2D g, int xOffset, int yOffset) {
        if (!isDead || (isDead && stateTimer < DEATH_DURATION)) {
            enemySprite.setOffsets(xOffset, yOffset);
            if (!facingRight) {
                g.translate((enemySprite.getX() + enemySprite.getWidth() / 2) + xOffset, 0);
                g.scale(-1, 1);
                g.translate(-(enemySprite.getX() + enemySprite.getWidth() / 2) - xOffset, 0);
                enemySprite.draw(g);
                g.translate((enemySprite.getX() + enemySprite.getWidth() / 2) + xOffset, 0);
                g.scale(-1, 1);
                g.translate(-(enemySprite.getX() + enemySprite.getWidth() / 2) - xOffset, 0);
            } else {
                enemySprite.draw(g);
            }
        }
    }
}