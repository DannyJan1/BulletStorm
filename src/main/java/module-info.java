/**
 * MODULE-INFO - Definiert das Java-Modul für unser Spiel.
 * Benötigte Bibliotheken: JavaFX (für Grafik) und FXGL (die Spiel-Engine).
 */
module dannyundjan.bulletstorm {
    requires javafx.controls;         // JavaFX-Steuerelemente
    requires javafx.fxml;             // JavaFX-FXML (wird für FXGL benötigt)
    requires com.almasb.fxgl.all;     // Die FXGL-Spiel-Engine

    // Erlaubt FXGL den Zugriff auf unsere Klassen
    opens dannyundjan.bulletstorm to javafx.fxml, com.almasb.fxgl.all;

    exports dannyundjan.bulletstorm;  // Macht unser Paket für andere Module sichtbar
}
