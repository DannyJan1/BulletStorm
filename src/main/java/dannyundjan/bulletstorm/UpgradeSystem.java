package dannyundjan.bulletstorm;

/**
 * Speichert den aktuellen Upgrade-Status des Spielers.
 */
public class UpgradeSystem {

    private int waffenSchadenStufe = 1;
    private boolean piercingFreigeschaltet = false;

    public boolean upgradeSchaden() {
        if (waffenSchadenStufe < 3) {
            waffenSchadenStufe++;
            return true;
        }
        return false;
    }

    public void freischaltenPiercing() {
        this.piercingFreigeschaltet = true;
    }

    public int getWaffenSchaden() {
        return waffenSchadenStufe;
    }

    public boolean hatPiercing() {
        return piercingFreigeschaltet;
    }

    public void reset() {
        waffenSchadenStufe = 1;
        piercingFreigeschaltet = false;
    }
}