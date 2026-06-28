package dannyundjan.bulletstorm;

import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.input.UserAction;
import javafx.geometry.Point2D;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class MainSettings extends GameApplication {

    public enum Type {
        PLAYER, ZOMBIE, BULLET, WALL
    }

    private static final double SPIELFELD_LINKS  = 0;
    private static final double SPIELFELD_RECHTS = 1920 - 50;
    private static final double SPIELFELD_OBEN   = 0;
    private static final double SPIELFELD_UNTEN  = 1080 - 50;
    private static final double SPIELER_SPEED    = 5.0;

    private Entity player;
    private Enemies enemiesManager;
    private UI uiManager;
    private CurrencyManager currencyManager;
    private UpgradeSystem upgradeSystem;
    private ShopManager shopManager;
    private AnimationManager animManager;

    private boolean shopOffen = false;
    private boolean inventoryOffen = false;
    private boolean istErsterStart = true;
    private static boolean inputEingerichtet = false;

    public Entity getPlayer()              { return player; }
    public Enemies getEnemiesManager()     { return enemiesManager; }
    public void setShopOffen(boolean b)    { this.shopOffen = b; }
    public void setInventoryOffen(boolean b) { this.inventoryOffen = b; }

    private boolean darfAgieren() {
        if (player == null || !player.isActive()) return false;
        if (shopOffen || inventoryOffen) return false;
        if (player.hasComponent(HealthComponent.class)) {
            return !player.getComponent(HealthComponent.class).istTot();
        }
        return true;
    }

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(1920);
        settings.setHeight(1080);
        settings.setTitle("BulletStorm");
        settings.setVersion("1.0");
        settings.setFullScreenAllowed(true);
        settings.setFullScreenFromStart(true);
        settings.setMainMenuEnabled(false);
        settings.setGameMenuEnabled(false);
    }

    @Override
    protected void initInput() {
        onKey(KeyCode.D, () -> { if(darfAgieren()) bewegeSpieler( SPIELER_SPEED, 0); });
        onKey(KeyCode.A, () -> { if(darfAgieren()) bewegeSpieler(-SPIELER_SPEED, 0); });
        onKey(KeyCode.W, () -> { if(darfAgieren()) bewegeSpieler(0, -SPIELER_SPEED); });
        onKey(KeyCode.S, () -> { if(darfAgieren()) bewegeSpieler(0,  SPIELER_SPEED); });

        onKeyDown(KeyCode.R, () -> {
            if (darfAgieren() && player.hasComponent(AttackComponent.class)) {
                player.getComponent(AttackComponent.class).starteNachladen();
            }
        });

        onBtn(MouseButton.PRIMARY, () -> {
            if (darfAgieren() && player.hasComponent(AttackComponent.class)) {
                player.getComponent(AttackComponent.class).schiessen();
            }
        });

        onKeyDown(KeyCode.ESCAPE, () -> new MainMenu().anzeigen());

        onKeyDown(KeyCode.F, () -> {
            if (!darfAgieren()) return;
            if (!upgradeSystem.hatSchockwelle() || !upgradeSystem.istSchockwelleBereit()) return;

            upgradeSystem.starteSchockwelleCooldown();
            animManager.schockwelleAnimieren();

            getGameWorld().getEntitiesByType(Type.ZOMBIE).forEach(zombie -> {
                if (zombie.getPosition().distance(player.getPosition()) < 400) {
                    Point2D richtung =
                            zombie.getPosition().subtract(player.getPosition()).normalize();
                    zombie.translate(richtung.multiply(250));

                    if (!zombie.getViewComponent().getChildren().isEmpty()) {
                        Rectangle zView = (Rectangle) zombie.getViewComponent().getChildren().get(0);
                        zView.setFill(Color.YELLOW);
                        runOnce(() -> { if (zombie.isActive()) zView.setFill(Color.RED); }, Duration.seconds(0.3));
                    }
                }
            });
        });
    }

    private void bewegeSpieler(double dx, double dy) {
        if (player == null || !player.isActive()) return;
        if (dx != 0) {
            player.translateX(dx);
            player.setX(Math.max(SPIELFELD_LINKS, Math.min(player.getX(), SPIELFELD_RECHTS)));
        }
        if (dy != 0) {
            player.translateY(dy);
            player.setY(Math.max(SPIELFELD_OBEN, Math.min(player.getY(), SPIELFELD_UNTEN)));
        }
    }

    @Override
    protected void initGame() {
        getGameScene().setBackgroundColor(Color.web("#D3D3D3"));

        GameOverMenu.zuruecksetzen();
        if (enemiesManager != null) enemiesManager.reset();

        currencyManager = new CurrencyManager();
        upgradeSystem   = new UpgradeSystem();
        shopManager     = new ShopManager(upgradeSystem);
        shopOffen       = false;
        inventoryOffen  = false;

        player = GameInitializer.createPlayer(upgradeSystem, this);
        animManager = new AnimationManager(getGameScene(), player);

        enemiesManager = new Enemies(this);
        enemiesManager.startSpawner();

        uiManager = new UI();
        GameInitializer.initUIAsync(uiManager);

        if (!inputEingerichtet) {
            inputEingerichtet = true;
            getInput().addAction(new UserAction("ShopOeffnen") {
                @Override
                protected void onActionBegin() {
                    if (player.hasComponent(HealthComponent.class)
                            && player.getComponent(HealthComponent.class).istTot()) return;
                    if (!shopOffen) {
                        shopOffen = true;
                        new ShopMenu(MainSettings.this, currencyManager, upgradeSystem, shopManager).anzeigen();
                    }
                }
            }, KeyCode.E);

            getInput().addAction(new UserAction("InventarOeffnen") {
                @Override
                protected void onActionBegin() {
                    if (player.hasComponent(HealthComponent.class)
                            && player.getComponent(HealthComponent.class).istTot()) return;
                    if (!inventoryOffen) {
                        inventoryOffen = true;
                        new InventoryMenu(MainSettings.this, upgradeSystem, currencyManager).anzeigen();
                    }
                }
            }, KeyCode.Q);
        }

        if (istErsterStart) {
            istErsterStart = false;
            new MainMenu().anzeigen();
        }
    }

    @Override
    protected void initPhysics() {
        PhysicsController.registerCollisions(this, upgradeSystem, currencyManager, enemiesManager, animManager);
    }

    @Override
    protected void onUpdate(double tpf) {
        upgradeSystem.updateCooldown(tpf);

        enemiesManager.updateMovement();
        enemiesManager.pruefeWelle();

        int spielerLeben = 0;
        if (player.isActive() && player.hasComponent(HealthComponent.class)) {
            spielerLeben = player.getComponent(HealthComponent.class).getLeben();
        }

        int aktuelleSchuesse = 0, maxMunition = 0;
        boolean amNachladen  = false;
        double fortschritt   = 0.0;

        if (player.isActive() && player.hasComponent(AttackComponent.class)) {
            AttackComponent attack = player.getComponent(AttackComponent.class);
            attack.synchronisiereMagazin();
            aktuelleSchuesse = attack.getAktuelleMunition();
            maxMunition      = attack.getMaxMagazin();
            amNachladen      = attack.istAmNachladen();
            fortschritt      = attack.getNachladeFortschritt();
        }

        uiManager.updateUI(
                enemiesManager.getAktuelleWelle(),
                enemiesManager.getLebendeZombiesAnzahl(),
                spielerLeben,
                aktuelleSchuesse,
                maxMunition,
                amNachladen,
                fortschritt,
                currencyManager.getAktuelleXP(),
                currencyManager.getBenoetigteXP(),
                currencyManager.getCredits()
        );
    }

    public static void main(String[] args) {
        GameApplication.launch(args);
    }
}
