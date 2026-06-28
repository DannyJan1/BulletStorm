package dannyundjan.bulletstorm;

/**
 * Verwaltet das exponentielle XP-System und die Credits des Spielers.
 */
public class CurrencyManager {

    private int credits = 0;
    private int aktuelleXP = 0;
    private int benoetigteXP = 50; // Startwert für das erste Level-Up

    /**
     * Wird aufgerufen, wenn der Spieler XP einsammelt.
     */
    public void xpHinzufuegen(int menge) {
        aktuelleXP += menge;
        System.out.println("XP gesammelt: " + aktuelleXP + " / " + benoetigteXP);

        // Exponentielles Level-Up System
        while (aktuelleXP >= benoetigteXP) {
            aktuelleXP -= benoetigteXP;
            credits++; // Spieler bekommt einen Kauf-Credit
            
            // Die benötigten XP steigen exponentiell an (Mal 1.5)
            benoetigteXP = (int) (benoetigteXP * 1.5);
            
            System.out.println("★ LEVEL UP! Credit erhalten! Nächstes Level bei: " + benoetigteXP + " XP");
        }
    }

    public boolean creditAusgeben() {
        if (credits > 0) {
            credits--;
            return true;
        }
        return false;
    }

    public int getCredits() {
        return credits;
    }

    public int getAktuelleXP() {
        return aktuelleXP;
    }

    public int getBenoetigteXP() {
        return benoetigteXP;
    }

    public void reset() {
        this.credits = 0;
        this.aktuelleXP = 0;
        this.benoetigteXP = 50;
    }
}