package dannyundjan.bulletstorm;

import com.almasb.fxgl.entity.component.Component;
import com.almasb.fxgl.texture.AnimatedTexture;
import com.almasb.fxgl.texture.AnimationChannel;
import javafx.util.Duration;
import javafx.scene.image.Image;
import static com.almasb.fxgl.dsl.FXGL.*;

/**
 * =========================================================================
 * [SPIELER-KOMPONENTE - OPTIMIERT FÜR NEUES 1024x1024 SPRITESHEET]
 * =========================================================================
 */
public class PlayerComponent extends Component {

    private AnimatedTexture texture;
    private AnimationChannel animIdle;
    private AnimationChannel animWalkSouth;
    private AnimationChannel animWalkNorth;
    private AnimationChannel animWalkEast;

    public PlayerComponent() {
        // Lädt dein neues Bild (muss 'player_spritesheet.png' heißen)
        Image spriteSheet = new Image(getClass().getResourceAsStream("/assets/textures/player_spritesheet.png"));

        // Das Bild ist in 8 Spalten unterteilt (4 für Gehen, 4 für Schießen).
        // Jede Kachel ist exakt 128x128 Pixel groß.
        
        // Reihe 'S' (Süden / Nach unten laufen) -> Start-Index 16, End-Index 19
        animWalkSouth = new AnimationChannel(spriteSheet, 8, 128, 128, Duration.seconds(0.6), 16, 19);
        
        // Reihe 'N' (Norden / Nach oben laufen) -> Start-Index 0, End-Index 3
        animWalkNorth = new AnimationChannel(spriteSheet, 8, 128, 128, Duration.seconds(0.6), 0, 3);
        
        // Reihe 'E' (Osten / Nach rechts laufen) -> Start-Index 8, End-Index 11
        animWalkEast = new AnimationChannel(spriteSheet, 8, 128, 128, Duration.seconds(0.6), 8, 11);
        
        // Standbild: Nimmt das erste Bild der Süd-Ansicht (Frontansicht)
        animIdle = new AnimationChannel(spriteSheet, 8, 128, 128, Duration.seconds(1.0), 16, 16);

        texture = new AnimatedTexture(animIdle);
    }

    @Override
    public void onAdded() {
        entity.getViewComponent().addChild(texture);
    }

    public void spieleLaufAnimationUnten() {
        if (texture != null && texture.getAnimationChannel() != animWalkSouth) {
            texture.loopAnimationChannel(animWalkSouth);
        }
    }

    public void spieleLaufAnimationOben() {
        if (texture != null && texture.getAnimationChannel() != animWalkNorth) {
            texture.loopAnimationChannel(animWalkNorth);
        }
    }

    public void spieleLaufAnimationSeitwaerts() {
        if (texture != null && texture.getAnimationChannel() != animWalkEast) {
            texture.loopAnimationChannel(animWalkEast);
        }
    }

    public void spieleIdleAnimation() {
        if (texture != null && texture.getAnimationChannel() != animIdle) {
            texture.loopAnimationChannel(animIdle);
        }
    }
}