package dannyundjan.bulletstorm;

import com.almasb.fxgl.entity.component.Component;
import com.almasb.fxgl.dsl.FXGL;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * ATTACK COMPONENT - Angriffs-Komponente.
 * Diese Komponente wird an den Spieler angehängt und erlaubt das Schießen und Nachladen.
 * Sie verwaltet Munition, Schuss-Cooldown und erstellt Kugeln.
 */
public class AttackComponent extends Component {

    private final UpgradeSystem upgrades;     // Zugriff auf Upgrade-Werte (Magazingröße, Nachladezeit)
    private int aktuelleMunition;              // Wie viele Schüsse sind noch im Magazin?
    private boolean amNachladen = false;      // Lädt der Spieler gerade nach?
    private double nachladeTimer = 0.0;       // Fortschritt des Nachladens (in Sekunden)

    private double schussCooldown = 0.0;                        // Wartezeit zwischen Schüssen
    private static final double MIN_SCHUSS_DELAY = 0.15;        // Mindestwartezeit (ca. 6,6 Schüsse pro Sekunde)

    public AttackComponent(UpgradeSystem upgrades) {
        this.upgrades = upgrades;
        this.aktuelleMunition = upgrades.getMaxMagazin();  // Volle Munition zu Beginn
    }

    public int getAktuelleMunition()    { return aktuelleMunition; }
    public int getMaxMagazin()          { return upgrades.getMaxMagazin(); }
    public boolean istAmNachladen()     { return amNachladen; }

    /**
     * Gibt den Nachlade-Fortschritt als Zahl zwischen 0.0 und 1.0 zurück.
     */
    public double getNachladeFortschritt() {
        if (!amNachladen) return 0.0;
        return nachladeTimer / upgrades.getNachladeZeit();
    }

    /**
     * Stellt sicher, dass die aktuelle Munition nicht größer als das Maximalmagazin ist.
     * (Wichtig nach einem Magazin-Upgrade)
     */
    public void synchronisiereMagazin() {
        if (!amNachladen && aktuelleMunition > upgrades.getMaxMagazin()) {
            aktuelleMunition = upgrades.getMaxMagazin();
        }
    }

    /**
     * Schießt eine Kugel in Richtung der Maus.
     * - Prüft, ob genug Munition da ist und ob der Cooldown abgelaufen ist
     * - Erstellt eine neue Kugel-Entität
     * - Wenn Munition leer: automatisch nachladen
     */
    public void schiessen() {
        synchronisiereMagazin();

        // Nicht schießen, wenn: nachgeladen wird, keine Munition, Cooldown aktiv oder Entität ungültig
        if (amNachladen || aktuelleMunition <= 0 || schussCooldown > 0 || entity == null) return;

        aktuelleMunition--;            // Eine Kugel verbrauchen
        schussCooldown = MIN_SCHUSS_DELAY;  // Cooldown zurücksetzen

        // Richtung berechnen: von Spieler-Mitte zur Maus-Position
        Point2D spielerMitte = entity.getPosition().add(25, 25);
        Point2D mausPos = FXGL.getInput().getMousePositionWorld();
        Point2D richtung = mausPos.subtract(spielerMitte).normalize();

        if (richtung.magnitude() < 0.001) return;  // Maus genau auf Spieler? Dann nicht schießen.

        // Kugel-Entität erstellen (schwarzes 15x5 Rechteck)
        FXGL.entityBuilder()
                .type(MainSettings.Type.BULLET)                // Typ: Kugel
                .at(spielerMitte.getX() - 7.5, spielerMitte.getY() - 2.5)  // Position (zentriert)
                .viewWithBBox(new Rectangle(15, 5, Color.BLACK))  // Optik: Schwarzes Rechteck
                .collidable()                                     // Kollisionen erkennen
                .rotate(Math.toDegrees(Math.atan2(richtung.getY(), richtung.getX()))) // In Mausrichtung drehen
                .with(new BulletComponent(richtung, upgrades.hatPiercing())) // Kugel-Komponente hinzufügen
                .buildAndAttach();

        // Wenn Magazin leer: automatisch nachladen
        if (aktuelleMunition <= 0) {
            starteNachladen();
        }
    }

    /**
     * Startet den Nachlade-Vorgang.
     * Lädt nur nach, wenn noch nicht voll und nicht bereits am Nachladen.
     */
    public void starteNachladen() {
        if (amNachladen || aktuelleMunition == upgrades.getMaxMagazin()) return;
        amNachladen = true;
        nachladeTimer = 0.0;  // Timer zurücksetzen
    }

    /**
     * Wird jeden Frame aufgerufen.
     * - Reduziert den Schuss-Cooldown
     * - Aktualisiert den Nachlade-Timer
     * - Wenn Nachladen fertig: Magazin füllen
     */
    @Override
    public void onUpdate(double tpf) {
        if (schussCooldown > 0) {
            schussCooldown -= tpf;  // Cooldown runterzählen
        }

        if (amNachladen) {
            nachladeTimer += tpf;                                 // Zeit hochzählen
            if (nachladeTimer >= upgrades.getNachladeZeit()) {    // Nachladezeit abgelaufen?
                aktuelleMunition = upgrades.getMaxMagazin();      // Magazin voll
                amNachladen = false;                               // Nachladen beendet
            }
        }
    }
}
