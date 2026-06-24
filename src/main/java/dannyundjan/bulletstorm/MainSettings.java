package dannyundjan.bulletstorm;

import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.util.Map;

public class MainSettings extends GameApplication {

    public enum Type {
        PLAYER, ZOMBIE, BULLET
    }

    private Entity player;
    private Enemies enemiesManager;
    private UI uiManager; 
    
    private CurrencyManager currencyManager;
    private UpgradeSystem upgradeSystem;
    
    private boolean shopOffen = false;
    private ShopMenu aktuellerShop;

    private boolean istErsterStart = true;

    public Entity getPlayer() {
        return player;
    }

    public Enemies getEnemiesManager() {
        return enemiesManager;
    }

    public void setShopOffen(boolean offen) {
        this.shopOffen = offen;
    }

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(1920);
        settings.setHeight(1080);
        settings.setTitle("BulletStorm");
        settings.setVersion("0.1");
        settings.setFullScreenAllowed(true);
        settings.setFullScreenFromStart(true);
        settings.setMainMenuEnabled(false); 
        settings.setGameMenuEnabled(false);
    }

    @Override
    protected void initInput() {
        double speed = 5.0;

        onKey(KeyCode.D, () -> { if (player != null && player.isActive()) player.translateX(speed); });
        onKey(KeyCode.A, () -> { if (player != null && player.isActive()) player.translateX(-speed); });
        onKey(KeyCode.W, () -> { if (player != null && player.isActive()) player.translateY(-speed); });
        onKey(KeyCode.S, () -> { if (player != null && player.isActive()) player.translateY(speed); });

        onBtnDown(MouseButton.PRIMARY, () -> {
            if (player != null && player.isActive() && player.hasComponent(AttackComponent.class)) {
                player.getComponent(AttackComponent.class).shoot();
            }
        });

        onKeyDown(KeyCode.ESCAPE, () -> {
            MainMenu hauptMenue = new MainMenu();
            hauptMenue.anzeigen();
        });

        onKeyDown(KeyCode.E, () -> {
            if (currencyManager != null && upgradeSystem != null) {
                if (!shopOffen) {
                    shopOffen = true;
                    aktuellerShop = new ShopMenu(this, currencyManager, upgradeSystem);
                    aktuellerShop.anzeigen();
                } else {
                    if (aktuellerShop != null) {
                        aktuellerShop.schliessen();
                    }
                }
            }
        });

        onKeyDown(KeyCode.Q, () -> {
            if (upgradeSystem != null && currencyManager != null) {
                InventoryMenu inv = new InventoryMenu(upgradeSystem, currencyManager);
                inv.anzeigen();
            }
        });
    }

    @Override
    protected void initGameVars(Map<String, Object> vars) {
        vars.put("pixelsMoved", 0);
    }

    @Override
    protected void initGame() {
        currencyManager = new CurrencyManager();
        upgradeSystem = new UpgradeSystem();

        player = entityBuilder()
                .type(Type.PLAYER)
                .at(1920 / 2.0 - 25, 1080 / 2.0 - 25)
                .viewWithBBox(new Rectangle(50, 50, Color.BLUE))
                .collidable()
                .with(new AttackComponent())
                .with(new HealthComponent(this))
                .buildAndAttach();

        enemiesManager = new Enemies(this);
        enemiesManager.startSpawner();
        
        uiManager = new UI();
        
        runOnce(() -> {
            if (uiManager != null) uiManager.initUI();
        }, Duration.seconds(0.1));

        if (istErsterStart) {
            istErsterStart = false; 
            MainMenu hauptMenue = new MainMenu();
            hauptMenue.anzeigen();
        }
    }

    public void spielZuruecksetzen() {
        getGameWorld().getEntitiesByType(Type.ZOMBIE).forEach(Entity::removeFromWorld);
        getGameWorld().getEntitiesByType(Type.BULLET).forEach(Entity::removeFromWorld);

        if (currencyManager != null) currencyManager.reset();
        if (upgradeSystem != null) upgradeSystem.reset();
        if (enemiesManager != null) enemiesManager.reset();

        if (player == null || !player.isActive()) {
            player = entityBuilder()
                    .type(Type.PLAYER)
                    .at(1920 / 2.0 - 25, 1080 / 2.0 - 25)
                    .viewWithBBox(new Rectangle(50, 50, Color.BLUE))
                    .collidable()
                    .with(new AttackComponent())
                    .with(new HealthComponent(this))
                    .buildAndAttach();
        } else {
            player.setPosition(1920 / 2.0 - 25, 1080 / 2.0 - 25);
            if (player.hasComponent(HealthComponent.class)) {
                player.getComponent(HealthComponent.class).setLeben(3);
            }
        }
    }

    @Override
    protected void initPhysics() {
        onCollisionBegin(Type.PLAYER, Type.ZOMBIE, (p, zombie) -> {
            if (p.hasComponent(HealthComponent.class)) {
                p.getComponent(HealthComponent.class).schadenZufuegen(1);
            }
        });
        
        onCollisionBegin(Type.BULLET, Type.ZOMBIE, (bullet, zombie) -> {
            if (upgradeSystem != null && !upgradeSystem.hatPiercing()) {
                bullet.removeFromWorld();
            }
            
            int aktuellesLeben = (Integer) zombie.getPropertyOptional("leben").orElse(1);
            int schaden = (upgradeSystem != null) ? upgradeSystem.getWaffenSchaden() : 1;
            aktuellesLeben -= schaden; 
            
            if (aktuellesLeben <= 0) {
                zombie.removeFromWorld(); 
                
                if (Math.random() > 0.5 && currencyManager != null) {
                    currencyManager.xpHinzufuegen(25); 
                }
                
                if (enemiesManager != null) {
                    enemiesManager.zombieGetoetet();
                }
            } else {
                zombie.setProperty("leben", aktuellesLeben);
                zombie.getViewComponent().clearChildren();
                zombie.getViewComponent().addChild(new Rectangle(40, 40, Color.DARKRED));
                
                runOnce(() -> {
                    zombie.getViewComponent().clearChildren();
                    zombie.getViewComponent().addChild(new Rectangle(40, 40, Color.RED));
                }, Duration.seconds(0.1));
            }
        });
    }

    @Override
    protected void onUpdate(double tpf) {
        if (enemiesManager != null) {
            enemiesManager.updateMovement();
            
            // 1. Spielerleben holen
            int spielerLeben = 0;
            if (player != null && player.isActive() && player.hasComponent(HealthComponent.class)) {
                spielerLeben = player.getComponent(HealthComponent.class).getLeben();
            }

            // 2. Munitionsdaten aus der AttackComponent auslesen
            int aktuelleSchuesse = 6;  // Fallback-Werte
            int maxMunition = 6;
            boolean amNachladen = false;
            double nachladeFortschritt = 0.0;

            if (player != null && player.isActive() && player.hasComponent(AttackComponent.class)) {
                AttackComponent attack = player.getComponent(AttackComponent.class);
                
                // HIER BITTE DEINE ECHTEN VARIABLEN/METHODEN AUS AttackComponent.java EINTRAGEN:
                // aktuelleSchuesse = attack.getAktuelleSchuesse();
                // maxMunition = attack.getMaxMunition();
                // amNachladen = attack.istAmNachladen();
                // nachladeFortschritt = attack.getNachladeFortschritt();
            }

            // 3. Alle Daten gesammelt an das UI übergeben
            if (uiManager != null && currencyManager != null) {
                uiManager.updateUI(
                    enemiesManager.getAktuelleWelle(), 
                    enemiesManager.getLebendeZombiesAnzahl(),
                    spielerLeben,
                    aktuelleSchuesse,
                    maxMunition,
                    amNachladen,
                    nachladeFortschritt,
                    currencyManager.getAktuelleXP(),
                    currencyManager.getBenoetigteXP(),
                    currencyManager.getCredits()
                );
            }
        }
    }

    public static void main(String[] args) {
        com.almasb.fxgl.app.GameApplication.launch(args);
    }
}