package dannyundjan.bulletstorm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * SHOP MANAGER - Shop-Manager.
 * Verwaltet die verfügbaren Upgrades, die im Shop angezeigt werden.
 * Bei jedem Shop-Besuch wird eine zufällige Auswahl von 3 Upgrades generiert.
 */
public class ShopManager {

    private final List<UpgradeTyp> aktuelleAuswahl = new ArrayList<>();  // Die aktuell angebotenen Upgrades
    private final UpgradeSystem upgrades;  // Zugriff auf Upgrade-Daten

    /**
     * ENUM: Alle möglichen Upgrade-Typen.
     */
    public enum UpgradeTyp {
        SCHADEN,      // Mehr Waffenschaden
        PIERCING,     // Durchschlagende Kugeln
        NACHLADEN,    // Schnelleres Nachladen
        MAGAZIN,      // Größeres Magazin
        LEBEN,        // Mehr Leben
        SCHOCKWELLE   // Schockwelle-Fähigkeit
    }

    public ShopManager(UpgradeSystem upgrades) {
        this.upgrades = upgrades;
        generiereNeueAuswahl();  // Beim Start direkt eine Auswahl generieren
    }

    public List<UpgradeTyp> getAktuelleAuswahl() { return aktuelleAuswahl; }

    /**
     * Generiert eine neue, zufällige Auswahl von bis zu 3 Upgrades.
     * Es werden nur Upgrades angeboten, die auch sinnvoll sind (z.B. kein Piercing, wenn bereits freigeschaltet).
     */
    public void generiereNeueAuswahl() {
        aktuelleAuswahl.clear();
        List<UpgradeTyp> alleMoeglichkeiten = new ArrayList<>();

        // Basis-Upgrades (immer verfügbar)
        alleMoeglichkeiten.add(UpgradeTyp.SCHADEN);
        alleMoeglichkeiten.add(UpgradeTyp.MAGAZIN);

        // Bedingte Upgrades (nur angeboten, wenn sie noch nicht max. sind)
        if (!upgrades.hatPiercing()) { alleMoeglichkeiten.add(UpgradeTyp.PIERCING); }
        if (upgrades.getNachladeZeit() > 0.5) { alleMoeglichkeiten.add(UpgradeTyp.NACHLADEN); }
        if (upgrades.getMaxLeben() < 5) { alleMoeglichkeiten.add(UpgradeTyp.LEBEN); }
        if (!upgrades.hatSchockwelle()) { alleMoeglichkeiten.add(UpgradeTyp.SCHOCKWELLE); }

        // Zufällig mischen
        Collections.shuffle(alleMoeglichkeiten);

        // Die ersten 3 (oder weniger, falls nicht genug Optionen) auswählen
        for (int i = 0; i < Math.min(3, alleMoeglichkeiten.size()); i++) {
            aktuelleAuswahl.add(alleMoeglichkeiten.get(i));
        }
    }
}
