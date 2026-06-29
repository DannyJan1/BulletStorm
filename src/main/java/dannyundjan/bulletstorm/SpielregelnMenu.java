package dannyundjan.bulletstorm;

// ===== JavaFX- und FXGL-Imports =====
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.scene.SubScene;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/**
 * SPIELREGELN MENU - Zeigt die Spielregeln und Steuerung an.
 * Wird vom Hauptmenü aus geöffnet und als SubScene dargestellt.
 */
public class SpielregelnMenu extends SubScene {

    public SpielregelnMenu() {
        // === HINTERGRUND ===
        Rectangle bg = new Rectangle(650, 650, Color.web("#1a1a2e"));
        bg.setStroke(Color.web("#4a4a8a"));
        bg.setStrokeWidth(4);
        bg.setArcWidth(15);
        bg.setArcHeight(15);

        // === TITEL ===
        Text titel = new Text("SPIELREGELN");
        titel.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        titel.setFill(Color.GOLD);

        // === REGEL-TEXT ===
        Text inhalt = new Text(
                "\u2022  Wellenbasierter Zombie-Survival\n"
                + "\u2022  Pro Welle erscheinen 5 Zombies mehr\n"
                + "\u2022  Jeder Zombie trifft mit 1 Schaden\n"
                + "\u2022  Nach 3s Pause startet die nächste Welle\n\n"
                + "STEUERUNG\n"
                + "WASD = Bewegen     Linksklick = Schießen\n"
                + "R = Nachladen      F = Schockwelle\n"
                + "E = Shop           Q = Inventar\n"
                + "ESC = Menü\n\n"
                + "SHOP (E)\n"
                + "\u2022  Schaden erhöhen (max. Stufe 3)\n"
                + "\u2022  Magazin vergrößern (+2 Schuss)\n"
                + "\u2022  Schnelleres Nachladen (min. 0,5s)\n"
                + "\u2022  Mehr Leben (max. 5)\n"
                + "\u2022  Durchschlag (Kugeln treffen mehrere)\n"
                + "\u2022  Schockwelle (F)\n\n"
                + "XP & CREDITS\n"
                + "\u2022  70% Chance: 25 XP pro Zombie-Kill\n"
                + "\u2022  Level-Up gibt 1 Credit\n"
                + "\u2022  XP-Bedarf steigt exponentiell (+50%)"
        );
        inhalt.setFont(Font.font("Arial", 15));
        inhalt.setFill(Color.LIGHTGRAY);
        inhalt.setLineSpacing(3);

        // === SCHLIEßEN-BUTTON ===
        Button closeBtn = new Button("Schließen  [ESC]");
        closeBtn.setPrefWidth(250);
        closeBtn.setFont(Font.font(14));
        closeBtn.setOnAction(e -> schliessen());

        // === LAYOUT ===
        VBox layout = new VBox(20, titel, inhalt, closeBtn);
        layout.setAlignment(Pos.CENTER);

        StackPane container = new StackPane(bg, layout);
        container.setPrefSize(1920, 1080);
        container.setAlignment(Pos.CENTER);

        getContentRoot().getChildren().add(container);

        // ESC schließt das Menü
        getContentRoot().addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                schliessen();
                e.consume();
            }
        });
    }

    // ===== SubScene-Methoden =====
    public void anzeigen()  { FXGL.getSceneService().pushSubScene(this); }
    public void schliessen() {
        FXGL.getSceneService().popSubScene();
        new MainMenu().anzeigen();  // Zurück zum Hauptmenü
    }
}
