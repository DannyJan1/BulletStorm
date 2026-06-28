package dannyundjan.bulletstorm;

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

public class SpielregelnMenu extends SubScene {

    public SpielregelnMenu() {
        Rectangle bg = new Rectangle(650, 650, Color.web("#1a1a2e"));
        bg.setStroke(Color.web("#4a4a8a"));
        bg.setStrokeWidth(4);
        bg.setArcWidth(15);
        bg.setArcHeight(15);

        Text titel = new Text("SPIELREGELN");
        titel.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        titel.setFill(Color.GOLD);

        Text inhalt = new Text(
                "\u2022  wellenbasierter Zombie-Survival\n"
                + "\u2022  pro Welle erscheinen 5 Zombies mehr\n"
                + "\u2022  jeder Zombie trifft mit 1 Schaden\n"
                + "\u2022  nach 3s Pause startet die n\u00e4chste Welle\n\n"
                + "STEURERUNG\n"
                + "WASD = Bewegen     Linksklick = Schie\u00dfen\n"
                + "R = Nachladen      F = Schockwelle\n"
                + "E = Shop           Q = Inventar\n"
                + "ESC = Men\u00fc\n\n"
                + "SHOP (E)\n"
                + "\u2022  Schaden erh\u00f6hen (max. Stufe 3)\n"
                + "\u2022  Magazin vergr\u00f6\u00dfern (+2 Schuss)\n"
                + "\u2022  schnelleres Nachladen (min. 0,5s)\n"
                + "\u2022  mehr Leben (max. 5)\n"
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

        Button closeBtn = new Button("Schlie\u00dfen  [ESC]");
        closeBtn.setPrefWidth(250);
        closeBtn.setFont(Font.font(14));
        closeBtn.setOnAction(e -> schliessen());

        VBox layout = new VBox(20, titel, inhalt, closeBtn);
        layout.setAlignment(Pos.CENTER);

        StackPane container = new StackPane(bg, layout);
        container.setPrefSize(1920, 1080);
        container.setAlignment(Pos.CENTER);

        getContentRoot().getChildren().add(container);

        getContentRoot().addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                schliessen();
                e.consume();
            }
        });
    }

    public void anzeigen()  { FXGL.getSceneService().pushSubScene(this); }
    public void schliessen() {
        FXGL.getSceneService().popSubScene();
        new MainMenu().anzeigen();
    }
}
