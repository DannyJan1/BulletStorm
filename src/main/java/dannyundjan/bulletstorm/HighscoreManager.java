package dannyundjan.bulletstorm;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class HighscoreManager {

    private static final HighscoreManager INSTANCE = new HighscoreManager();
    private static final int MAX_EINTRAEGE = 10;
    private static final String DATEI = "highscore.dat";

    private final List<Integer> eintraege = new ArrayList<>();

    private HighscoreManager() {
        laden();
    }

    public static HighscoreManager getInstance() {
        return INSTANCE;
    }

    public void eintragHinzufuegen(int welle) {
        if (welle < 1) return;
        eintraege.add(welle);
        insertionSort();
        while (eintraege.size() > MAX_EINTRAEGE) {
            eintraege.remove(eintraege.size() - 1);
        }
        speichern();
    }

    public List<Integer> getEintraege() {
        return new ArrayList<>(eintraege);
    }

    private void insertionSort() {
        for (int i = 1; i < eintraege.size(); i++) {
            int key = eintraege.get(i);
            int j = i - 1;
            while (j >= 0 && eintraege.get(j) < key) {
                eintraege.set(j + 1, eintraege.get(j));
                j--;
            }
            eintraege.set(j + 1, key);
        }
    }

    private void speichern() {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(DATEI))) {
            for (int welle : eintraege) {
                w.write(String.valueOf(welle));
                w.newLine();
            }
        } catch (IOException e) {
            // Datei darf fehlen
        }
    }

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
            // Datei existiert noch nicht
        }
        insertionSort();
    }
}
