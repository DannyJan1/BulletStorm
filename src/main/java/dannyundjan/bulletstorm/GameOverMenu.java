package dannyundjan.bulletstorm;

// ===== FXGL-Imports =====
import static com.almasb.fxgl.dsl.FXGL.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.control.Button;
import javafx.geometry.Pos;

/**
 * GAME OVER MENU - Der "Game Over"-Bildschirm.
 * Wird angezeigt, wenn der Spieler stirbt.
 * Zeigt die erreichte Welle und bietet Neustart oder Hauptmenü an.
 */
public class GameOverMenu {

    private StackPane menuPane;                     // Das UI-Element (wird über das Spiel gelegt)

    private static boolean istSichtbar = false;     // Ist das Menü gerade sichtbar? (Verhindert Doppel-Öffnung)

    /**
     * Setzt den Sichtbarkeits-Status zurück (für Neustart).
     */
    public static void zuruecksetzen() {
        istSichtbar = false;
    }

    /**
     * Zeigt den GameOver-Bildschirm an.
     * @param erreichteWelle Die Welle, in der der Spieler gestorben ist
     */
    public void anzeigen(int erreichteWelle) {
        if (istSichtbar || menuPane != null) return;  // Nicht doppelt öffnen
        istSichtbar = true;

        getGameController().pauseEngine();  // Spiel pausieren

        // === HALBDURCHSICHTIGER SCHWARZER HINTERGRUND ===
        Rectangle hintergrund = new Rectangle(1920, 1080, Color.rgb(0, 0, 0, 0.85));

        // === GAME OVER TITEL ===
        Text txtGameOver = new Text("GAME OVER");
        txtGameOver.setFont(Font.font("Arial", FontWeight.BOLD, 65));
        txtGameOver.setFill(Color.RED);

        // === STATISTIK ===
        Text txtStatistik = new Text("Du bist in Welle " + erreichteWelle + " gestorben!");
        txtStatistik.setFont(Font.font("Arial", 28));
        txtStatistik.setFill(Color.WHITE);

        // === BUTTON: ERNEUT VERSUCHEN ===
        Button btnRestart = new Button("Erneut versuchen");
        btnRestart.setStyle("-fx-font-size: 24px; -fx-background-color: #ff0000; -fx-text-fill: white; -fx-padding: 10 20 10 20; -fx-cursor: hand; -fx-min-width: 300px;");
        btnRestart.setOnAction(e -> {
            getGameScene().removeUINode(menuPane);
            menuPane = null;
            istSichtbar = false;
            getInput().clearAll();              // Alle Tasten zurücksetzen
            getGameController().resumeEngine();  // Engine fortsetzen
            getGameController().startNewGame(); // Neues Spiel starten
        });

        // === BUTTON: ZUM HAUPTMENÜ ===
        Button btnMainMenu = new Button("Zum Hauptmenü");
        btnMainMenu.setStyle("-fx-font-size: 24px; -fx-background-color: #444444; -fx-text-fill: white; -fx-padding: 10 20 10 20; -fx-cursor: hand; -fx-min-width: 300px;");
        btnMainMenu.setOnAction(e -> {
            getGameScene().removeUINode(menuPane);
            menuPane = null;
            istSichtbar = false;
            getGameController().resumeEngine();
            getGameController().startNewGame();
            MainMenu.zuruecksetzen();           // Hauptmenü zurücksetzen
            new MainMenu().anzeigen();          // Hauptmenü anzeigen
        });

        // === LAYOUT ===
        VBox vBox = new VBox(20, txtGameOver, txtStatistik, btnRestart, btnMainMenu);
        vBox.setAlignment(Pos.CENTER);

        menuPane = new StackPane(hintergrund, vBox);
        getGameScene().addUINode(menuPane);
    }
}
