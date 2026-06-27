package dannyundjan.bulletstorm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ShopManager {

    private final List<UpgradeTyp> aktuelleAuswahl = new ArrayList<>();
    private final UpgradeSystem upgrades;

    public enum UpgradeTyp {
        SCHADEN, PIERCING, NACHLADEN, MAGAZIN, LEBEN, SCHOCKWELLE
    }

    public ShopManager(UpgradeSystem upgrades) {
        this.upgrades = upgrades;
        generiereNeueAuswahl();
    }

    public List<UpgradeTyp> getAktuelleAuswahl() { return aktuelleAuswahl; }

    public void generiereNeueAuswahl() {
        aktuelleAuswahl.clear();
        List<UpgradeTyp> alleMoeglichkeiten = new ArrayList<>();

        alleMoeglichkeiten.add(UpgradeTyp.SCHADEN);
        alleMoeglichkeiten.add(UpgradeTyp.MAGAZIN);

        if (!upgrades.hatPiercing()) { alleMoeglichkeiten.add(UpgradeTyp.PIERCING); }
        if (upgrades.getNachladeZeit() > 0.5) { alleMoeglichkeiten.add(UpgradeTyp.NACHLADEN); }
        if (upgrades.getMaxLeben() < 5) { alleMoeglichkeiten.add(UpgradeTyp.LEBEN); }
        
        // Schockwelle nur anbieten, wenn man sie noch nicht besitzt
        if (!upgrades.hatSchockwelle()) { alleMoeglichkeiten.add(UpgradeTyp.SCHOCKWELLE); }

        Collections.shuffle(alleMoeglichkeiten);

        for (int i = 0; i < Math.min(3, alleMoeglichkeiten.size()); i++) {
            aktuelleAuswahl.add(alleMoeglichkeiten.get(i));
        }
    }
}