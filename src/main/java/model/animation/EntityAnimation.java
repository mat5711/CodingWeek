package model.animation;



import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * La classe CharacterAnimation gère les animations d'une entité en utilisant un sprite sheet.
 * Elle permet de définir différentes animations en fonction des états de l'entité.
 */
public class EntityAnimation {
    private final ImageView spriteView;
    private Map<CharacterState, AnimationData> animations;
    private Timeline currentAnimation;
    private CharacterState currentState;
    private Map<EntityAnimation.CharacterState, Integer> animationsFrameCounts;

    public enum CharacterState {
        IDLE,
        ATTACK,
        DEATH,
        MOVE,
        HIT
    }

    /**
     * Classe interne représentant les données nécessaires pour une animation spécifique.
     */
    private static class AnimationData {
        final Image spriteSheet;
        final Timeline timeline;
        final int frameWidth;
        final int frameHeight;

        AnimationData(Image spriteSheet, Timeline timeline, int frameWidth, int frameHeight) {
            this.spriteSheet = spriteSheet;
            this.timeline = timeline;
            this.frameWidth = frameWidth;
            this.frameHeight = frameHeight;
        }
    }

    /**
     * Constructeur de CharacterAnimation.
     * Initialise une vue d'image (spriteView) et une structure pour stocker les animations.
     */
    public EntityAnimation() {
        this.spriteView = new ImageView();
        this.animations = new HashMap<>();
        this.animationsFrameCounts = new HashMap<>();
        this.currentState = CharacterState.IDLE;


    }


    /**
     * Ajoute une animation pour un état spécifique de l'entité.
     *
     * @param state        L'état de l'entité.
     * @param spriteSheetPath Le chemin de l'image du sprite sheet.
     * @param frameCount   Le nombre de frames dans le sprite sheet.
     * @param frameWidth   La largeur de chaque frame.
     * @param frameHeight  La hauteur de chaque frame.
     * @param frameDuration La durée de chaque frame.
     */
    public void addAnimation(CharacterState state, String spriteSheetPath, int frameCount, int frameWidth, int frameHeight, Duration frameDuration) {
        Image spriteSheet = new Image(spriteSheetPath);

        Timeline timeline = new Timeline();
        for (int i = 0; i < frameCount; i++) {
            final int frameIndex = i;
            KeyFrame keyFrame = new KeyFrame(
                    frameDuration.multiply(i),
                    event -> updateFrame(state, frameIndex)
            );
            timeline.getKeyFrames().add(keyFrame);
        }

        timeline.setCycleCount(Animation.INDEFINITE);
        AnimationData animData = new AnimationData(spriteSheet, timeline, frameWidth, frameHeight);
        animations.put(state, animData);
        animationsFrameCounts.put(state, frameCount);

        // Initialiser la première animation
        if (spriteView.getImage() == null) {

            spriteView.setImage(spriteSheet);
            spriteView.setViewport(new Rectangle2D(0, 0, frameWidth, frameHeight));
        }
    }

    /**
     * Ajoute plusieurs animations à partir de listes d'états et de chemins de sprite sheets.
     *
     * @param states           Liste des états.
     * @param spriteSheetPaths Liste des chemins des sprite sheets correspondants.
     * @param frameCounts      Liste des nombres de frames pour chaque animation.
     * @param frameWidth       Largeur de chaque frame.
     * @param frameHeight      Hauteur de chaque frame.
     * @param frameDuration    Durée de chaque frame.
     */
    public void addAnimations(List<CharacterState> states,List<String> spriteSheetPaths,
                              List<Integer> frameCounts, int frameWidth, int frameHeight,
                              Duration frameDuration) {
        if (states.size() != spriteSheetPaths.size() || states.size() != frameCounts.size()) {
            throw new IllegalArgumentException("The size of states, spriteSheetPaths and frameCounts must be the same.");
        }
        for (int i = 0; i < states.size(); i++) {
            addAnimation(states.get(i), spriteSheetPaths.get(i), frameCounts.get(i), frameWidth, frameHeight, frameDuration);
        }
    }

    /**
     * Retourne le nombre de frames pour un état donné.
     *
     * @param state L'état de l'animation.
     * @return Le nombre de frames pour cet état.
     */
    public int getFrameCount(CharacterState state) {
        return animationsFrameCounts.get(state);
    }

    /**
     * Change l'état actuel de l'animation et joue l'animation associée.
     *
     * @param newState Le nouvel état d'animation.
     */
    public void setState(CharacterState newState) {
        if (currentAnimation != null) {
            currentAnimation.stop();
        }

        AnimationData newAnimData = animations.get(newState);
        if (newAnimData != null) {
            spriteView.setImage(newAnimData.spriteSheet);
            currentAnimation = newAnimData.timeline;
            currentState = newState;
            currentAnimation.play();
        }
    }





    /**
     * Met à jour l'affichage du sprite pour une frame donnée.
     *
     * @param state      L'état associé à cette frame.
     * @param frameIndex L'index de la frame à afficher.
     */
    private void updateFrame(CharacterState state, int frameIndex) {
        AnimationData animData = animations.get(state);
        if (animData != null) {
            if (spriteView.getImage() != animData.spriteSheet) {
                spriteView.setImage(animData.spriteSheet);
            }
            spriteView.setViewport(new Rectangle2D(
                    frameIndex * animData.frameWidth, 0,
                    animData.frameWidth, animData.frameHeight
            ));
        }
    }



    public ImageView getSpriteView() {
        return spriteView;
    }

    public CharacterState getCurrentState() {
        return currentState;
    }

    public void stopAnimation() {
        if (currentAnimation != null) {
            currentAnimation.stop();
        }
    }



    public void resumeAnimation() {
        if (currentAnimation != null) {
            currentAnimation.play();
        }
    }
}

/**
 * Classe SpriteAnimation pour gérer des animations simples basées sur des frames.
 */
class SpriteAnimation {
    private final Timeline timeline;
    private final ImageView imageView;
    private final int frameCount;
    private final int frameWidth;
    private final int frameHeight;
    private int currentFrame;

    /**
     * Constructeur de la classe SpriteAnimation.
     *
     * @param imageView    L'objet ImageView à animer.
     * @param spriteSheet  L'image du sprite sheet.
     * @param frameCount   Le nombre total de frames.
     * @param frameWidth   La largeur d'une frame.
     * @param frameHeight  La hauteur d'une frame.
     * @param frameDuration La durée d'affichage de chaque frame.
     */
    public SpriteAnimation(ImageView imageView, Image spriteSheet, int frameCount, int frameWidth, int frameHeight, Duration frameDuration) {
        this.imageView = imageView;
        this.frameCount = frameCount;
        this.frameWidth = frameWidth;
        this.frameHeight = frameHeight;
        this.currentFrame = 0;

        imageView.setImage(spriteSheet);
        imageView.setViewport(new javafx.geometry.Rectangle2D(0, 0, frameWidth, frameHeight));

        timeline = new Timeline(
                new KeyFrame(frameDuration, event -> nextFrame())
        );
        timeline.setCycleCount(Animation.INDEFINITE);
    }

    private void nextFrame() {
        currentFrame = (currentFrame + 1) % frameCount;
        imageView.setViewport(new javafx.geometry.Rectangle2D(
                currentFrame * frameWidth, 0, frameWidth, frameHeight
        ));
    }

    public void play() {
        timeline.play();
    }

    public void stop() {
        timeline.stop();
        currentFrame = 0;
        imageView.setViewport(new javafx.geometry.Rectangle2D(0, 0, frameWidth, frameHeight));
    }
}