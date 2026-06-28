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
        PLAYER, ZOMBIE, BULLET, WALL
    }

    // Spielfeld-Grenzen (etwas kleiner als das Fenster, damit der Spieler nicht am Rand klebt)
    private static final double SPIELFELD_LINKS  = 0;
    private static final double SPIELFELD_RECHTS = 1920 - 50; // 50 = Spielerbreite
    private static final double SPIELFELD_OBEN   = 0;
    private static final double SPIELFELD_UNTEN  = 1080 - 50; // 50 = Spielerhöhe

    private Entity player;
    private Enemies enemiesManager;
    private UI uiManager;
    private CurrencyManager currencyManager;
    private UpgradeSystem upgradeSystem;
    private ShopManager shopManager;

    private boolean shopOffen = false;
    private ShopMenu aktuellerShop;
    private boolean inventoryOffen = false;
    private InventoryMenu aktuellesInventory;
    private boolean istErsterStart = true;

    public Entity getPlayer() { return player; }
    public Enemies getEnemiesManager() { return enemiesManager; }
    public void setShopOffen(boolean offen) { this.shopOffen = offen; }
    public void setInventoryOffen(boolean offen) { this.inventoryOffen = offen; }

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(1920);
        settings.setHeight(1080);
        settings.setTitle("BulletStorm - Terminal Edition");
        settings.setVersion("0.4");
        settings.setFullScreenAllowed(true);
        settings.setFullScreenFromStart(true);
        settings.setMainMenuEnabled(false);
        settings.setGameMenuEnabled(false);
    }

    @Override
    protected void initInput() {
        double speed = 5.0;

        // Spieler bewegen – aber nur innerhalb des Spielfelds (clamp = Wert auf Min/Max begrenzen)
        onKey(KeyCode.D, () -> {
            if (player != null && player.isActive()) {
                player.translateX(speed);
                // Rechte Grenze: wenn der Spieler zu weit rechts ist, zurücksetzen
                if (player.getX() > SPIELFELD_RECHTS) player.setX(SPIELFELD_RECHTS);
            }
        });
        onKey(KeyCode.A, () -> {
            if (player != null && player.isActive()) {
                player.translateX(-speed);
                if (player.getX() < SPIELFELD_LINKS) player.setX(SPIELFELD_LINKS);
            }
        });
        onKey(KeyCode.W, () -> {
            if (player != null && player.isActive()) {
                player.translateY(-speed);
                if (player.getY() < SPIELFELD_OBEN) player.setY(SPIELFELD_OBEN);
            }
        });
        onKey(KeyCode.S, () -> {
            if (player != null && player.isActive()) {
                player.translateY(speed);
                if (player.getY() > SPIELFELD_UNTEN) player.setY(SPIELFELD_UNTEN);
            }
        });

        // Schießen mit Linksklick
        onBtnDown(MouseButton.PRIMARY, () -> {
            if (player != null && player.isActive() && player.hasComponent(AttackComponent.class)) {
                player.getComponent(AttackComponent.class).schiessen();
            }
        });

        // ESC = Hauptmenü öffnen
        onKeyDown(KeyCode.ESCAPE, () -> { new MainMenu().anzeigen(); });

        // E = Shop öffnen/schließen
        onKeyDown(KeyCode.E, () -> {
            if (currencyManager != null && upgradeSystem != null && shopManager != null) {
                if (!shopOffen) {
                    shopOffen = true;
                    aktuellerShop = new ShopMenu(this, currencyManager, upgradeSystem, shopManager);
                    aktuellerShop.anzeigen();
                } else {
                    if (aktuellerShop != null) aktuellerShop.schliessen();
                }
            }
        });

        // Q = Inventar öffnen/schließen
        onKeyDown(KeyCode.Q, () -> {
            if (upgradeSystem != null && currencyManager != null) {
                if (!inventoryOffen) {
                    inventoryOffen = true;
                    aktuellesInventory = new InventoryMenu(this, upgradeSystem, currencyManager);
                    aktuellesInventory.anzeigen();
                } else {
                    if (aktuellesInventory != null) aktuellesInventory.schliessen();
                }
            }
        });

        // F = Schockwelle auslösen (nur wenn freigeschaltet und Cooldown vorbei)
        onKeyDown(KeyCode.F, () -> {
            if (upgradeSystem != null && upgradeSystem.hatSchockwelle()
                    && upgradeSystem.istSchockwelleBereit()
                    && player != null && player.isActive()) {

                upgradeSystem.starteSchockwelleCooldown();

                // Alle Zombies im Umkreis von 400px wegschleudern
                getGameWorld().getEntitiesByType(Type.ZOMBIE).forEach(zombie -> {
                    if (zombie.getPosition().distance(player.getPosition()) < 400) {
                        javafx.geometry.Point2D fluchtRichtung =
                            zombie.getPosition().subtract(player.getPosition()).normalize();
                        zombie.translate(fluchtRichtung.multiply(250));

                        // Kurz gelb einfärben als visuelles Feedback
                        zombie.getViewComponent().clearChildren();
                        zombie.getViewComponent().addChild(new Rectangle(40, 40, Color.YELLOW));
                        runOnce(() -> {
                            zombie.getViewComponent().clearChildren();
                            zombie.getViewComponent().addChild(new Rectangle(40, 40, Color.RED));
                        }, Duration.seconds(0.3));
                    }
                });
            }
        });
    }

    @Override
    protected void initGameVars(Map<String, Object> vars) {
        vars.put("pixelsMoved", 0);
    }

    @Override
    protected void initGame() {
        getGameScene().setBackgroundColor(Color.web("#D3D3D3"));

        // Alle Manager neu erstellen (wird bei jedem Spielstart aufgerufen)
        currencyManager = new CurrencyManager();
        upgradeSystem   = new UpgradeSystem();
        shopManager     = new ShopManager(upgradeSystem);

        // Spieler in der Mitte des Spielfelds erstellen
        player = entityBuilder()
                .type(Type.PLAYER)
                .at(1920 / 2.0 - 25, 1080 / 2.0 - 25)
                .viewWithBBox(new Rectangle(50, 50, Color.BLUE))
                .collidable()
                .with(new AttackComponent(upgradeSystem))
                .with(new HealthComponent(this, upgradeSystem))
                .buildAndAttach();

        enemiesManager = new Enemies(this);
        enemiesManager.startSpawner();

        // UI leicht verzögert laden, damit FXGL die Szene fertig aufgebaut hat
        uiManager = new UI();
        runOnce(() -> { if (uiManager != null) uiManager.initUI(); }, Duration.seconds(0.1));

        // Beim allerersten Start das Hauptmenü zeigen
        if (istErsterStart) {
            istErsterStart = false;
            new MainMenu().anzeigen();
        }
    }

    @Override
    protected void initPhysics() {
        // Spieler wird von Zombie getroffen → 1 Schaden
        onCollisionBegin(Type.PLAYER, Type.ZOMBIE, (p, zombie) -> {
            if (p.hasComponent(HealthComponent.class))
                p.getComponent(HealthComponent.class).schadenZufuegen(1);
        });

        // Kugel trifft Wand → Kugel verschwindet
        onCollisionBegin(Type.BULLET, Type.WALL, (bullet, wall) -> {
            bullet.removeFromWorld();
        });

        // Spieler läuft gegen Wand → leicht zurückdrängen
        onCollisionBegin(Type.PLAYER, Type.WALL, (p, wall) -> {
            p.translate(getInput().getVectorToMouse(p.getPosition()).normalize().multiply(2).multiply(-1));
        });

        // Kugel trifft Zombie
        onCollisionBegin(Type.BULLET, Type.ZOMBIE, (bullet, zombie) -> {
            // Kugel entfernen – außer bei Piercing (Durchschlag)
            if (upgradeSystem != null && !upgradeSystem.hatPiercing())
                bullet.removeFromWorld();

            // Schaden berechnen und auf den Zombie anwenden
            int aktuellesLeben = (Integer) zombie.getPropertyOptional("leben").orElse(1);
            int schaden = (upgradeSystem != null) ? upgradeSystem.getWaffenSchaden() : 1;
            aktuellesLeben -= schaden;

            if (aktuellesLeben <= 0) {
                // Zombie stirbt
                zombie.removeFromWorld();

                // 50% Chance auf XP-Drop (gewollt – macht das Spiel spannender)
                if (Math.random() > 0.5 && currencyManager != null)
                    currencyManager.xpHinzufuegen(25);

                if (enemiesManager != null) enemiesManager.zombieGetoetet();
            } else {
                // Zombie überlebt, kurz dunkelrot einfärben als Schadens-Feedback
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
        // Schockwellen-Cooldown herunterzählen
        if (upgradeSystem != null) {
            upgradeSystem.updateCooldown(tpf);
        }

        if (enemiesManager != null) {
            enemiesManager.updateMovement();

            // Spieler-Leben auslesen für die UI
            int spielerLeben = 0;
            if (player != null && player.isActive() && player.hasComponent(HealthComponent.class)) {
                spielerLeben = player.getComponent(HealthComponent.class).getLeben();
            }

            // Munitions-Infos auslesen für die UI
            int aktuelleSchuesse = 6, maxMunition = 6;
            boolean amNachladen = false;
            double nachladeFortschritt = 0.0;
            if (player != null && player.isActive() && player.hasComponent(AttackComponent.class)) {
                AttackComponent attack = player.getComponent(AttackComponent.class);
                aktuelleSchuesse    = attack.getAktuelleMunition();
                maxMunition         = attack.getMaxMagazin();
                amNachladen         = attack.istAmNachladen();
                nachladeFortschritt = attack.getNachladeFortschritt();
            }

            // UI aktualisieren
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