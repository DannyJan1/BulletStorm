package dannyundjan.bulletstorm;

public class UpgradeSystem {

    private int waffenSchaden = 1;
    private boolean hatPiercing = false;
    private double nachladeZeit = 2.0; 
    private int maxMagazin = 6;        
    private int maxLeben = 3;          
    
    private int schadenStufe = 1;
    private int magazinStufe = 1;
    private int nachladeStufe = 1;
    private int lebenStufe = 1;

    private boolean schockwelleFreigeschaltet = false;
    private double schockwelleCooldownTimer = 0.0;
    
    // GEÄNDERT: Cooldown für die Balance auf 10 Sekunden erhöht
    private final double COOLDOWN_DAUER = 10.0; 

    public void reset() {
        this.waffenSchaden = 1;
        this.hatPiercing = false;
        this.nachladeZeit = 2.0;
        this.maxMagazin = 6;
        this.maxLeben = 3;
        this.schadenStufe = 1;
        this.magazinStufe = 1;
        this.nachladeStufe = 1;
        this.lebenStufe = 1;
        this.schockwelleFreigeschaltet = false;
        this.schockwelleCooldownTimer = 0.0;
    }

    public int getUpgradeKosten(ShopManager.UpgradeTyp typ) {
        switch (typ) {
            case SCHADEN: return (schadenStufe >= 3) ? 2 : 1;
            case PIERCING: return 3;
            case SCHOCKWELLE: return 2;
            case LEBEN: return (lebenStufe >= 2) ? 2 : 1;
            default: return 1;
        }
    }

    public int getSchadenStufe() { return schadenStufe; }
    public boolean upgradeSchaden() { this.waffenSchaden++; this.schadenStufe++; return true; }

    public int getMagazinStufe() { return magazinStufe; }
    public boolean erhoeheMagazin() { this.maxMagazin += 2; this.magazinStufe++; return true; }

    public int getNachladeStufe() { return nachladeStufe; }
    public boolean verbessereNachladeGeschwindigkeit() { 
        if (this.nachladeZeit > 0.5) { this.nachladeZeit -= 0.3; this.nachladeStufe++; return true; }
        return false;
    }

    public int getLebenStufe() { return lebenStufe; }
    public boolean erhoeheMaxLeben() {
        if (this.maxLeben < 5) { this.maxLeben++; this.lebenStufe++; return true; }
        return false;
    }

    public boolean hatPiercing() { return hatPiercing; }
    public boolean freischaltenPiercing() { if (!hatPiercing) { this.hatPiercing = true; return true; } return false; }

    public boolean hatSchockwelle() { return schockwelleFreigeschaltet; }
    public boolean freischaltenSchockwelle() { if (!schockwelleFreigeschaltet) { this.schockwelleFreigeschaltet = true; return true; } return false; }

    public boolean istSchockwelleBereit() { return schockwelleCooldownTimer <= 0.0; }
    public void starteSchockwelleCooldown() { this.schockwelleCooldownTimer = COOLDOWN_DAUER; }
    public double getAktuellenCooldown() { return Math.max(0.0, schockwelleCooldownTimer); }

    public void updateCooldown(double tpf) {
        if (schockwelleCooldownTimer > 0) {
            schockwelleCooldownTimer -= tpf;
        }
    }

    public int getWaffenSchaden() { return waffenSchaden; }
    public double getNachladeZeit() { return nachladeZeit; }
    public int getMaxMagazin() { return maxMagazin; }
    public int getMaxLeben() { return maxLeben; }
}