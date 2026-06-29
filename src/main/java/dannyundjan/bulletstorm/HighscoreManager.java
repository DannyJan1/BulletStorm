package dannyundjan.bulletstorm;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * HIGHSCORE MANAGER - Bestenlisten-Manager (Singleton).
 * Speichert die erreichten Wellen als Highscore in einer Datei (highscore.dat).
 * Die Liste ist auf 10 Einträge begrenzt und absteigend sortiert (beste Welle zuerst).
 */
public class HighscoreManager {

    // Singleton: Es gibt nur EINE Instanz dieser Klasse
    private static final HighscoreManager INSTANCE = new HighscoreManager();

    private static final int MAX_EINTRAEGE = 10;                 // Maximal 10 Einträge in der Bestenliste
    private static final String DATEI = "highscore.dat";         // Dateiname zum Speichern

    private final List<Integer> eintraege = new ArrayList<>();   // Liste aller Einträge

    /**
     * Privater Konstruktor (Singleton).
     * Lädt die gespeicherten Highscores aus der Datei.
     */
    private HighscoreManager() {
        laden();  // Beim Start: vorhandene Highscores laden
    }

    /**
     * Gibt die einzige Instanz zurück (Singleton-Zugriff).
     */
    public static HighscoreManager getInstance() {
        return INSTANCE;
    }

    /**
     * Fügt einen neuen Highscore-Eintrag hinzu.
     * Sortiert automatisch und speichert in der Datei.
     * @param welle Die erreichte Welle
     */
    public void eintragHinzufuegen(int welle) {
        if (welle < 1) return;                     // Ungültige Werte ignorieren
        eintraege.add(welle);                       // Neuen Eintrag hinzufügen
        insertionSort();                            // Absteigend sortieren
        while (eintraege.size() > MAX_EINTRAEGE) { // Maximal 10 Einträge behalten
            eintraege.remove(eintraege.size() - 1);
        }
        speichern();  // In Datei speichern
    }

    /**
     * Gibt eine Kopie der Bestenliste zurück.
     */
    public List<Integer> getEintraege() {
        return new ArrayList<>(eintraege);
    }

    /**
     * Sortiert die Liste absteigend (Insertion Sort).
     * Größte Zahl (beste Welle) zuerst.
     */
    private void insertionSort() {
        for (int i = 1; i < eintraege.size(); i++) {
            int key = eintraege.get(i);
            int j = i - 1;
            while (j >= 0 && eintraege.get(j) < key) {   // Absteigend sortieren
                eintraege.set(j + 1, eintraege.get(j));
                j--;
            }
            eintraege.set(j + 1, key);
        }
    }

    /**
     * Speichert die Bestenliste in der Datei "highscore.dat".
     * Jede Zeile = eine erreichte Welle.
     */
    private void speichern() {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(DATEI))) {
            for (int welle : eintraege) {
                w.write(String.valueOf(welle));
                w.newLine();
            }
        } catch (IOException e) {
            // Falls die Datei nicht geschrieben werden kann -> ignorieren
        }
    }

    /**
     * Lädt die Bestenliste aus der Datei "highscore.dat".
     */
    private void laden() {
        eintraege.clear();
        try (BufferedReader r = new BufferedReader(new FileReader(DATEI))) {
            String zeile;
            while ((zeile = r.readLine()) != null) {
                zeile = zeile.trim();
                if (!zeile.isEmpty()) {
                    eintraege.add(Integer.parseInt(zeile));
                }
            }
        } catch (IOException | NumberFormatException e) {
            // Falls die Datei nicht existiert oder fehlerhaft ist -> ignorieren
        }
        insertionSort();  // Geladene Einträge sortieren
    }
}
