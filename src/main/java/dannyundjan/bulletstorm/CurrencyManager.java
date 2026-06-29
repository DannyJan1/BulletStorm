package dannyundjan.bulletstorm;

/**
 * CURRENCY MANAGER - Währungs-Manager.
 * Verwaltet XP (Erfahrungspunkte) und Credits (Geld zum Einkaufen).
 * Wenn genug XP gesammelt wurde: Level-Up mit 1 Credit Belohnung.
 */
public class CurrencyManager {

    private int credits       = 0;     // Credits (Währung zum Kaufen von Upgrades)
    private int aktuelleXP    = 0;     // Aktuelle Erfahrungspunkte
    private int benoetigteXP  = 50;    // XP, die für das nächste Level-Up nötig sind
    private int aktuellesLevel = 1;    // Aktuelles Level des Spielers

    /**
     * Fügt XP hinzu und prüft auf Level-Up.
     * Bei jedem Level-Up gibt es 1 Credit und der XP-Bedarf steigt um 50%.
     */
    public void xpHinzufuegen(int menge) {
        if (menge <= 0) return;
        aktuelleXP += menge;

        // Level-Up-Schleife (falls mehrere Level auf einmal erreicht werden)
        while (aktuelleXP >= benoetigteXP) {
            aktuelleXP   -= benoetigteXP;     // Überschüssige XP behalten
            credits++;                         // 1 Credit Belohnung
            aktuellesLevel++;                   // Level steigt
            benoetigteXP = (int) (benoetigteXP * 1.5);  // Nächstes Level braucht 50% mehr XP
        }
    }

    /**
     * Gibt Credits aus, wenn genug vorhanden sind.
     * Gibt true zurück, wenn der Kauf erfolgreich war.
     */
    public boolean creditsAusgeben(int anzahl) {
        if (credits >= anzahl) { credits -= anzahl; return true; }
        return false;
    }

    public int getCredits()        { return credits; }
    public int getAktuelleXP()     { return aktuelleXP; }
    public int getBenoetigteXP()   { return benoetigteXP; }
    public int getAktuellesLevel() { return aktuellesLevel; }
}
