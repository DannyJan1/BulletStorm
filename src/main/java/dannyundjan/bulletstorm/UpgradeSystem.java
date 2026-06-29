package dannyundjan.bulletstorm;

/**
 * UPGRADE SYSTEM - Upgrade-System.
 * Speichert alle aktuellen Werte für Waffen-Upgrades, Leben und Fähigkeiten.
 * Jedes Upgrade hat eine Stufe, die im Shop erhöht werden kann.
 */
public class UpgradeSystem {

    // ===== Aktuelle Werte (werden durch Upgrades verbessert) =====
    private int waffenSchaden = 1;    // Schaden pro Kugel (Start: 1)
    private boolean hatPiercing = false;  // Kugeln durchschlagen Gegner?
    private double nachladeZeit = 2.0;    // Zeit zum Nachladen in Sekunden (Start: 2s)
    private int maxMagazin = 6;           // Maximale Magazingröße (Start: 6 Schuss)
    private int maxLeben = 3;             // Maximale Leben (Start: 3 Herzen)

    // ===== Stufen (für Anzeige im Inventar) =====
    private int schadenStufe = 1;
    private int magazinStufe = 1;
    private int nachladeStufe = 1;
    private int lebenStufe = 1;

    // ===== Schockwelle (Spezialfähigkeit) =====
    private boolean schockwelleFreigeschaltet = false;  // Freigeschaltet?
    private double schockwelleCooldownTimer = 0.0;      // Cooldown-Zeit
    private final double COOLDOWN_DAUER = 10.0;          // 10 Sekunden Cooldown

    /**
     * Gibt die Kosten für ein bestimmtes Upgrade zurück.
     * Die Kosten steigen mit der Stufe (z.B. Schaden Stufe 3 kostet 2 Credits).
     */
    public int getUpgradeKosten(ShopManager.UpgradeTyp typ) {
        switch (typ) {
            case SCHADEN: return (schadenStufe >= 3) ? 2 : 1;
            case PIERCING: return 3;
            case SCHOCKWELLE: return 2;
            case LEBEN: return (lebenStufe >= 2) ? 2 : 1;
            default: return 1;
        }
    }

    // ===== Getter und Upgrade-Methoden für Waffenschaden =====
    public int getSchadenStufe() { return schadenStufe; }
    public boolean upgradeSchaden() { this.waffenSchaden++; this.schadenStufe++; return true; }

    // ===== Getter und Upgrade-Methoden für Magazin =====
    public int getMagazinStufe() { return magazinStufe; }
    public boolean erhoeheMagazin() { this.maxMagazin += 2; this.magazinStufe++; return true; }

    // ===== Getter und Upgrade-Methoden für Nachlade-Geschwindigkeit =====
    public int getNachladeStufe() { return nachladeStufe; }
    public boolean verbessereNachladeGeschwindigkeit() {
        if (this.nachladeZeit > 0.5) { this.nachladeZeit -= 0.3; this.nachladeStufe++; return true; }
        return false;  // Minimum 0,5 Sekunden
    }

    // ===== Getter und Upgrade-Methoden für Leben =====
    public int getLebenStufe() { return lebenStufe; }
    public boolean erhoeheMaxLeben() {
        if (this.maxLeben < 5) { this.maxLeben++; this.lebenStufe++; return true; }
        return false;  // Maximum 5 Herzen
    }

    // ===== Getter und Upgrade-Methoden für Piercing =====
    public boolean hatPiercing() { return hatPiercing; }
    public boolean freischaltenPiercing() { if (!hatPiercing) { this.hatPiercing = true; return true; } return false; }

    // ===== Getter und Upgrade-Methoden für Schockwelle =====
    public boolean hatSchockwelle() { return schockwelleFreigeschaltet; }
    public boolean freischaltenSchockwelle() { if (!schockwelleFreigeschaltet) { this.schockwelleFreigeschaltet = true; return true; } return false; }

    public boolean istSchockwelleBereit() { return schockwelleCooldownTimer <= 0.0; }
    public void starteSchockwelleCooldown() { this.schockwelleCooldownTimer = COOLDOWN_DAUER; }
    public double getAktuellenCooldown() { return Math.max(0.0, schockwelleCooldownTimer); }

    /**
     * Aktualisiert den Cooldown-Timer der Schockwelle.
     * Wird jeden Frame von der Spiel-Schleife aufgerufen.
     */
    public void updateCooldown(double tpf) {
        if (schockwelleCooldownTimer > 0) {
            schockwelleCooldownTimer -= tpf;  // Cooldown runterzählen
        }
    }

    // ===== Einfache Getter für die aktuellen Werte =====
    public int getWaffenSchaden() { return waffenSchaden; }
    public double getNachladeZeit() { return nachladeZeit; }
    public int getMaxMagazin() { return maxMagazin; }
    public int getMaxLeben() { return maxLeben; }
}
