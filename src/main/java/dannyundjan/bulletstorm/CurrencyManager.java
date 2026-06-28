package dannyundjan.bulletstorm;

public class CurrencyManager {

    private int credits       = 0;
    private int aktuelleXP    = 0;
    private int benoetigteXP  = 50;
    private int aktuellesLevel = 1;

    public void xpHinzufuegen(int menge) {
        if (menge <= 0) return;
        aktuelleXP += menge;

        while (aktuelleXP >= benoetigteXP) {
            aktuelleXP   -= benoetigteXP;
            credits++;
            aktuellesLevel++;
            benoetigteXP = (int) (benoetigteXP * 1.5);
        }
    }

    public boolean creditsAusgeben(int anzahl) {
        if (credits >= anzahl) { credits -= anzahl; return true; }
        return false;
    }

    public int getCredits()        { return credits; }
    public int getAktuelleXP()     { return aktuelleXP; }
    public int getBenoetigteXP()   { return benoetigteXP; }
    public int getAktuellesLevel() { return aktuellesLevel; }
}
