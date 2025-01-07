package model;

import java.io.Serializable;
import java.util.Timer;
import java.util.TimerTask;

public class Hourglass implements Serializable {
    private static final long serialVersionUID = 5L;

    private long duration; // Durée du sablier en millisecondes
    private Timer timer;
    private boolean active;
    private long startTime;
    private long remainingTime;
    private TimerTask callback;

    /**
     * Constructeur pour initialiser le sablier avec une durée donnée.
     *
     * @param durationInMilliSeconds La durée du sablier en millisecondes.
     */
    public Hourglass(long durationInMilliSeconds) {
        this.duration = durationInMilliSeconds;
        this.timer = new Timer();
        this.active = false;
        this.remainingTime = durationInMilliSeconds;
    }

    /**
     * Démarre le sablier avec un TimerTask qui sera appelé une fois que le
     * compte à rebours est terminé.
     *
     * @param callback La tâche à exécuter une fois que la durée est écoulée.
     */
    public void start(TimerTask callback) {
        System.out.println("Hourglass.start : " + this);
        if (active) {
            System.out.println("Le sablier est déjà actif !");
            return;
        }
        this.callback = callback;

        active = true;
        startTime = System.currentTimeMillis();

        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                active = false; // Le sablier devient inactif une fois la durée écoulée
                if (callback != null) {
                    callback.run(); // Appel de la méthode de callback
                }
            }
        }, remainingTime);
    }

    public void stop() {
        if (active) {
            timer.cancel(); // Annule le timer
            active = false;
        }
    }

    public void pause() {
        System.out.println("Hourglass.pause : " + this);
        if (active) {
            timer.cancel(); // Annule le timer
            active = false;
            long elapsedTime = System.currentTimeMillis() - startTime;
            remainingTime -= elapsedTime; // Met à jour le temps restant
            System.out.println("Hourglass.paused");
        }
    }

    public void resume() {
        System.out.println("Hourglass.resume : " + this);
        // Continue la dernière tâche
        if (!active && remainingTime > 0) {
            timer = new Timer(); // Reinitialize the timer
            start(callback); // Redémarre le sablier avec le temps restant
        }
    }

    public boolean isActive() {
        return active;
    }

    public void setDuration(long durationInMilliSeconds) {
        this.duration = durationInMilliSeconds;
        this.remainingTime = durationInMilliSeconds;
    }

    public long getDuration() {
        return duration;
    }

    public Timer getTimer() {
        return timer;
    }

    public int getRemainingTime() {
        if (!active) {
            return (int) (remainingTime / 1000); // Return remaining time in seconds
        }
        long elapsedTime = System.currentTimeMillis() - startTime;
        return (int) ((remainingTime - elapsedTime) / 1000); // Return remaining time in seconds
    }

    public void reset() {
        this.remainingTime = duration;
        this.active = false;
        this.startTime = 0;
        this.timer.cancel();
        this.timer = new Timer();

    }
}