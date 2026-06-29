package dannyundjan.bulletstorm;

// ===== FXGL-Imports (die Spiel-Engine, die wir nutzen) =====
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

/**
 * MAIN SETTINGS - Die Hauptklasse des Spiels.
 * Hier wird alles gestartet: Spieler, Gegner, UI, Tasteneingaben.
 * Diese Klasse erbt von "GameApplication" (FXGL), damit es ein Spiel wird.
 */
public class MainSettings extends GameApplication {

    // ===== ENUM: Die verschiedenen Objekt-Typen im Spiel =====
    public enum Type {
        PLAYER,   // Der Spieler
        ZOMBIE,   // Die Gegner
        BULLET,   // Die Kugeln
        WALL      // Wände (Hindernisse)
    }

    // ===== SPIELFELD-GRENZEN (damit der Spieler nicht rausläuft) =====
    private static final double GRENZE_LINKS  = 0;            // Linke Kante
    private static final double GRENZE_RECHTS = 1920 - 50;    // Rechte Kante (Bildschirmbreite minus Spielerbreite)
    private static final double GRENZE_OBEN   = 0;            // Obere Kante
    private static final double GRENZE_UNTEN  = 1080 - 50;    // Untere Kante (Bildschirmhöhe minus Spielerhöhe)
    private static final double SPIELER_SPEED = 5.0;          // Wie schnell sich der Spieler bewegt

    // ===== Wichtige Spiel-Objekte =====
    private Entity player;              // Der Spieler (eine FXGL-Entität)
    private Enemies enemiesManager;     // Der Gegner-Manager (kümmert sich um Zombies)
    private UI uiManager;               // Die Benutzeroberfläche (Anzeigen)
    private CurrencyManager currencyManager;  // Verwaltet XP und Credits
    private UpgradeSystem upgradeSystem;      // Verwaltet alle Upgrades
    private ShopManager shopManager;          // Verwaltet den Shop
    private AnimationManager animManager;     // Verwaltet Animationen

    // ===== Zustände (Menüs offen oder zu?) =====
    private boolean shopOffen = false;         // Ist der Shop gerade geöffnet?
    private boolean inventoryOffen = false;    // Ist das Inventar gerade geöffnet?
    private boolean istErsterStart = true;     // Ist es der erste Start? (dann Hauptmenü zeigen)
    private static boolean inputEingerichtet = false;  // Wurden die Tasten schon einmal eingerichtet?

    // ===== Getter-Methoden (damit andere Klassen auf diese Daten zugreifen können) =====
    public Entity getPlayer()              { return player; }
    public Enemies getEnemiesManager()     { return enemiesManager; }
    public void setShopOffen(boolean b)    { this.shopOffen = b; }
    public void setInventoryOffen(boolean b) { this.inventoryOffen = b; }

    /**
     * Darf der Spieler agieren? (sich bewegen, schießen, etc.)
     * Nein, wenn: Spieler tot, Menü offen, Shop offen oder Inventar offen.
     */
    private boolean darfAgieren() {
        if (player == null || !player.isActive()) return false;
        if (shopOffen || inventoryOffen) return false;
        if (player.hasComponent(HealthComponent.class)) {
            return !player.getComponent(HealthComponent.class).istTot();
        }
        return true;
    }

    // ===== 1. SPIEL-EINSTELLUNGEN (Fenstergröße, Titel, etc.) =====
    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(1920);              // Breite: 1920 Pixel
        settings.setHeight(1080);             // Höhe: 1080 Pixel (Full HD)
        settings.setTitle("BulletStorm");     // Titel des Fensters
        settings.setVersion("1.0");           // Version
        settings.setFullScreenAllowed(true);  // Vollbild erlaubt
        settings.setFullScreenFromStart(true);// Startet direkt im Vollbild
        settings.setMainMenuEnabled(false);   // Kein FXGL-eigenes Menü
        settings.setGameMenuEnabled(false);   // Kein FXGL-eigenes Spielmenü
    }

    // ===== 2. TASTEN-EINGABEN (was passiert bei welcher Taste?) =====
    @Override
    protected void initInput() {
        // WASD - Bewegung (jedes Drücken bewegt den Spieler in die Richtung)
        onKey(KeyCode.D, () -> { if(darfAgieren()) bewegeSpieler( SPIELER_SPEED, 0); });  // D = nach rechts
        onKey(KeyCode.A, () -> { if(darfAgieren()) bewegeSpieler(-SPIELER_SPEED, 0); });  // A = nach links
        onKey(KeyCode.W, () -> { if(darfAgieren()) bewegeSpieler(0, -SPIELER_SPEED); });  // W = nach oben
        onKey(KeyCode.S, () -> { if(darfAgieren()) bewegeSpieler(0,  SPIELER_SPEED); });  // S = nach unten

        // R = Nachladen (Waffe neu laden)
        onKeyDown(KeyCode.R, () -> {
            if (darfAgieren() && player.hasComponent(AttackComponent.class)) {
                player.getComponent(AttackComponent.class).starteNachladen();
            }
        });

        // Linksklick = Schießen
        onBtn(MouseButton.PRIMARY, () -> {
            if (darfAgieren() && player.hasComponent(AttackComponent.class)) {
                player.getComponent(AttackComponent.class).schiessen();
            }
        });

        // ESC = Hauptmenü öffnen
        onKeyDown(KeyCode.ESCAPE, () -> new MainMenu().anzeigen());

        // F = Schockwelle (spezielle Fähigkeit, die Gegner wegstößt)
        onKeyDown(KeyCode.F, () -> {
            if (!darfAgieren()) return;                                          // Darf der Spieler überhaupt?
            if (!upgradeSystem.hatSchockwelle() || !upgradeSystem.istSchockwelleBereit()) return;  // Schockwelle freigeschaltet und bereit?

            upgradeSystem.starteSchockwelleCooldown();  // Cooldown starten
            animManager.schockwelleAnimieren();          // Animation abspielen

            // Alle Zombies im Umkreis von 400 Pixeln wegstoßen
            getGameWorld().getEntitiesByType(Type.ZOMBIE).forEach(zombie -> {
                if (zombie.getPosition().distance(player.getPosition()) < 400) {
                    // Richtung vom Spieler weg berechnen
                    Point2D richtung = zombie.getPosition().subtract(player.getPosition()).normalize();
                    zombie.translate(richtung.multiply(250));  // Zombie 250 Pixel wegstoßen

                    // Zombie kurz gelb färben als visuelles Feedback
                    if (!zombie.getViewComponent().getChildren().isEmpty()) {
                        Rectangle zView = (Rectangle) zombie.getViewComponent().getChildren().get(0);
                        zView.setFill(Color.YELLOW);
                        runOnce(() -> { if (zombie.isActive()) zView.setFill(Color.RED); }, Duration.seconds(0.3));
                    }
                }
            });
        });
    }

    /**
     * Bewegt den Spieler um dx/dy Pixel, aber nicht über die Spielfeld-Grenzen hinaus.
     */
    private void bewegeSpieler(double dx, double dy) {
        if (player == null || !player.isActive()) return;
        if (dx != 0) {
            player.translateX(dx);
            player.setX(Math.max(GRENZE_LINKS, Math.min(player.getX(), GRENZE_RECHTS)));
        }
        if (dy != 0) {
            player.translateY(dy);
            player.setY(Math.max(GRENZE_OBEN, Math.min(player.getY(), GRENZE_UNTEN)));
        }
    }

    // ===== 3. SPIEL STARTEN (Initialisierung) =====
    @Override
    protected void initGame() {
        getGameScene().setBackgroundColor(Color.web("#D3D3D3"));  // Hintergrundfarbe: Hellgrau

        GameOverMenu.zuruecksetzen();          // GameOver-Status zurücksetzen
        if (enemiesManager != null) enemiesManager.reset();  // Falls schon einmal gespielt: Gegner zurücksetzen

        // Manager erstellen (für Währung, Upgrades, Shop)
        currencyManager = new CurrencyManager();
        upgradeSystem   = new UpgradeSystem();
        shopManager     = new ShopManager(upgradeSystem);
        shopOffen       = false;
        inventoryOffen  = false;

        // Spieler erstellen (Mitte des Bildschirms)
        player = GameInitializer.createPlayer(upgradeSystem, this);
        animManager = new AnimationManager(getGameScene(), player);

        // Gegner-Manager erstellen und Spawner starten (Zombies erscheinen)
        enemiesManager = new Enemies(this);
        enemiesManager.startSpawner();

        // UI (Benutzeroberfläche) erstellen
        uiManager = new UI();
        GameInitializer.initUIAsync(uiManager);

        // Tasten für Shop (E) und Inventar (Q) einrichten (nur einmal)
        if (!inputEingerichtet) {
            inputEingerichtet = true;
            getInput().addAction(new UserAction("ShopOeffnen") {
                @Override
                protected void onActionBegin() {
                    // Wenn Spieler tot, nichts tun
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
                    // Wenn Spieler tot, nichts tun
                    if (player.hasComponent(HealthComponent.class)
                            && player.getComponent(HealthComponent.class).istTot()) return;
                    if (!inventoryOffen) {
                        inventoryOffen = true;
                        new InventoryMenu(MainSettings.this, upgradeSystem, currencyManager).anzeigen();
                    }
                }
            }, KeyCode.Q);
        }

        // Beim ersten Start Hauptmenü anzeigen
        if (istErsterStart) {
            istErsterStart = false;
            new MainMenu().anzeigen();
        }
    }

    // ===== 4. PHYSIK (Kollisionen registrieren) =====
    @Override
    protected void initPhysics() {
        PhysicsController.registerCollisions(this, upgradeSystem, currencyManager, enemiesManager, animManager);
    }

    // ===== 5. SPIEL-SCHLEIFE (wird jeden Frame aufgerufen) =====
    @Override
    protected void onUpdate(double tpf) {
        upgradeSystem.updateCooldown(tpf);  // Cooldown der Schockwelle aktualisieren

        enemiesManager.updateMovement();    // Zombies bewegen sich auf Spieler zu
        enemiesManager.pruefeWelle();       // Prüfen, ob neue Welle starten muss

        // Spieler-Leben auslesen
        int spielerLeben = 0;
        if (player.isActive() && player.hasComponent(HealthComponent.class)) {
            spielerLeben = player.getComponent(HealthComponent.class).getLeben();
        }

        // Munitions-Daten auslesen
        int aktuelleSchuesse = 0, maxMunition = 0;
        boolean amNachladen  = false;
        double fortschritt   = 0.0;

        if (player.isActive() && player.hasComponent(AttackComponent.class)) {
            AttackComponent attack = player.getComponent(AttackComponent.class);
            attack.synchronisiereMagazin();          // Magazingröße anpassen (falls Upgrade gekauft)
            aktuelleSchuesse = attack.getAktuelleMunition();
            maxMunition      = attack.getMaxMagazin();
            amNachladen      = attack.istAmNachladen();
            fortschritt      = attack.getNachladeFortschritt();
        }

        // UI aktualisieren (alle Anzeigen auf dem Bildschirm)
        uiManager.updateUI(
                enemiesManager.getAktuelleWelle(),      // Aktuelle Wellennummer
                enemiesManager.getLebendeZombiesAnzahl(),// Noch lebende Zombies
                spielerLeben,                           // Leben des Spielers
                aktuelleSchuesse,                       // Aktuelle Munition
                maxMunition,                            // Maximalmagazin
                amNachladen,                             // Lädt er gerade?
                fortschritt,                             // Fortschritt des Nachladens
                currencyManager.getAktuelleXP(),        // Aktuelle XP
                currencyManager.getBenoetigteXP(),      // Für Level-Up benötigte XP
                currencyManager.getCredits()            // Credits (zum Einkaufen)
        );
    }

    // ===== MAIN-METHODE (Startpunkt des Spiels) =====
    public static void main(String[] args) {
        GameApplication.launch(args);  // FXGL starten
    }
}
